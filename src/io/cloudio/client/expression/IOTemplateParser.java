/*
 * Copyright (c) 2014 - present CloudIO Inc.
 * 440 N. Wolfe Rd., Sunnyvale, CA 94085
 * All rights reserved.
 *
 * This software is the confidential and proprietary information of
 * CloudIO Inc. ("Confidential Information").  You shall not disclose
 * such Confidential Information and shall use it only in accordance
 * with the terms of the license agreement you entered into with CloudIO.
 */
package io.cloudio.client.expression;

import java.util.EmptyStackException;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Stack;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringEscapeUtils;

import com.google.gwt.core.ext.TreeLogger;
import com.google.gwt.core.ext.TreeLogger.Type;
import com.google.gwt.core.ext.UnableToCompleteException;

import io.cloudio.client.expression.IOTemplateParser.ContentChunk.ContentType;



public class IOTemplateParser {

	private static final Pattern INVOKE_PATTERN = Pattern.compile("\\{\\[([^\\]]+)\\]\\}");
	private static final Pattern PARAM_PATTERN = Pattern
			.compile("\\{((?:[a-zA-Z_0-9\\.]+|#)(?:\\:[^\\}\\(]+(?:\\([^\\)]+\\))?)?)\\}");

	private static final Pattern TAG_PATTERN = Pattern.compile("<io([^>]+)>");
	private static final Pattern TAG_CLOSE_PATTERN = Pattern.compile("</io>");

	private static final Pattern NON_LITERAL_PATTERN = Pattern.compile(PARAM_PATTERN.pattern() + "|"
			+ TAG_PATTERN.pattern() + "|" + TAG_CLOSE_PATTERN.pattern() + "|" + INVOKE_PATTERN);

	private static final Pattern ATTR_PATTERN = Pattern.compile("(if|for)=(?:\"([^\">]+)\"|\\'([^\\'>]+)\\')");
	private final TreeLogger logger;

	public IOTemplateParser(TreeLogger logger) {
		this.logger = logger;
	}

	public IOTemplateParser() {
		this(new TreeLogger() {

			@Override
			public TreeLogger branch(Type type, String msg, Throwable caught, HelpInfo helpInfo) {
				return null;
			}

			@Override
			public boolean isLoggable(Type type) {
				return false;
			}

			@Override
			public void log(Type type, String msg, Throwable caught, HelpInfo helpInfo) {

			}
		});
	}

	public static void main(String[] args) throws UnableToCompleteException {
		String template = "<!-- hello.html file -->\n" + "  <div>\n" + "    <p>\n"
				+ "      Hello {person.name}! Kids with age &gt; 3: \n" + "      <io for='person.kids'>\n"
				+ "        <io if=\"age &gt; 3\">\n" + "          {name} age:{age} math:{[age+3]}\n" + "        </io>\n"
				+ "      </io>\n" + "    </p>\n" + "  </div>";
		IOTemplateParser templateParser = new IOTemplateParser();
		TemplateModel model = templateParser.parse(template);
		
		int size = model.children.size();
		TemplateChunk chunk;
		for (int i = 0; i < size; i++) {
			chunk = model.children.get(i);
			System.out.println(chunk.toString());
		}
		System.out.println(model.toString());
	}

	public TemplateModel parse(String template) throws UnableToCompleteException {
		// look for parameters or tags (Consider combining into one pattern)
		TemplateModel model = new TemplateModel();
		Stack<ContainerTemplateChunk> stack = new Stack<ContainerTemplateChunk>();
		stack.push(model);
		Matcher m = NON_LITERAL_PATTERN.matcher(template);
		int lastMatchEnd = 0;
		while (m.find()) {
			// range of the current non-literal
			int begin = m.start(), end = m.end();
			String currentMatch = template.substring(begin, end);

			// if there was content since the last non-literal chunk, track it
			if (lastMatchEnd < begin) {
				ContentChunk c = literal(template.substring(lastMatchEnd, begin));
				stack.peek().children.add(c);
				log(c);
			}

			// move the last match pointer
			lastMatchEnd = end;

			// io tag starting
			Matcher tagOpenMatch = TAG_PATTERN.matcher(currentMatch);
			if (tagOpenMatch.matches()) {
				ControlChunk c = new ControlChunk();
				c.controls = new HashMap<String, String>();
				String attrs = tagOpenMatch.group(1).trim();
				Matcher attrMatcher = ATTR_PATTERN.matcher(attrs);
				while (attrMatcher.find()) {
					// should be if or for
					String key = attrMatcher.group(1);
					// must be html-decoded
					String encodedValue = attrMatcher.group(2) == null ? attrMatcher.group(3) : attrMatcher.group(2);
					String value = StringEscapeUtils.unescapeXml(encodedValue);
					c.controls.put(key, value);
				}
				stack.peek().children.add(c);
				stack.push(c);
				log(c);
				continue;
			}

			// io tag ending
			Matcher tagCloseMatch = TAG_CLOSE_PATTERN.matcher(currentMatch);
			if (tagCloseMatch.matches()) {
				TemplateChunk c;
				try {
					c = stack.pop();
				} catch (EmptyStackException ex) {
					logger.log(Type.ERROR, "Too many </io> tags");
					throw new UnableToCompleteException();
				}
				log(c);
				continue;
			}

			// reference (code)
			Matcher codeMatch = INVOKE_PATTERN.matcher(currentMatch);
			if (codeMatch.matches()) {
				ContentChunk c = new ContentChunk();
				c.type = ContentType.CODE;
				c.content = codeMatch.group(1);
				stack.peek().children.add(c);
				log(c);
				continue;
			}

			// reference (param)
			Matcher paramMatch = PARAM_PATTERN.matcher(currentMatch);
			if (paramMatch.matches()) {
				ContentChunk c = new ContentChunk();
				c.type = ContentType.REFERENCE;
				c.content = paramMatch.group(1);
				stack.peek().children.add(c);
				log(c);
				continue;
			}
		}
		// handle trailing content
		if (lastMatchEnd < template.length()) {
			ContentChunk c = literal(template.substring(lastMatchEnd));
			log(c);
			model.children.add(c);
		}
		if (model != stack.peek()) {
			logger.log(Type.ERROR, "Too few </io> tags");
			throw new UnableToCompleteException();
		}
		return model;
	}

	private ContentChunk literal(String match) {
		// Get the content, and crop out whitespace between tags
		// TODO provide a way to turn this functionality on and off
		ContentChunk c = new ContentChunk();
		c.content = match.replaceAll("\\>\\s+\\<", "><");
		c.type = ContentType.LITERAL;
		return c;
	}

	private void log(TemplateChunk c) {
		if (c instanceof ContentChunk) {
			logger.log(Type.DEBUG, "xtemplate[" + ((ContentChunk) c).type + "]:\t" + ((ContentChunk) c).content);
		} else if (c instanceof ContainerTemplateChunk) {
			ContainerTemplateChunk cont = (ContainerTemplateChunk) c;
			if (cont.children.size() == 0) {
				logger.log(Type.DEBUG, "xtemplate[container start]");
			} else {
				logger.log(Type.DEBUG, "xtemplate[container end]");
			}
		}
	}

	public static class TemplateModel extends ContainerTemplateChunk {
		@Override
		public String toString() {
			return "Root of template";
		}
	}

	public static class ControlChunk extends ContainerTemplateChunk {
		public Map<String, String> controls;

		@Override
		public String toString() {
			StringBuilder sb = new StringBuilder();
			sb.append("<io>").append(controls).append("[").append('\n');
			for (TemplateChunk c : children) {
				sb.append(c.toString()).append('\n');
			}
			sb.append("]");
			return sb.toString();
		}
	}

	public static class ContentChunk extends TemplateChunk {
		public enum ContentType {
			LITERAL, REFERENCE, CODE
		}

		public ContentType type;
		public String content;

		@Override
		public String toString() {
			return type + ": " + content;
		}
	}

	public abstract static class TemplateChunk {

	}

	public abstract static class ContainerTemplateChunk extends TemplateChunk {
		public final List<TemplateChunk> children = new LinkedList<TemplateChunk>();
	}
}
