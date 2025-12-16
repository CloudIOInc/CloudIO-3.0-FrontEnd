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

import java.util.Iterator;

/**
 * Expression tokenizer that allows to iterate over a {@link String} expression
 * token by token. Blank characters will be skipped.
 */

public class Tokenizer implements Iterator<Tokenizer.Token> {

  public static class Token {
    String token;

    public String getToken() {
      return token;
    }

    public void setToken(String token) {
      this.token = token;
    }

    public int getPos() {
      return pos + 1;
    }

    public void setPos(int pos) {
      this.pos = pos;
    }

    int pos;

    public Token() {
      this(null, -1);
    }

    public Token(String token, int pos) {
      this.token = token;
      this.pos = pos;
    }

    @Override
    public String toString() {
      return token;
    }
  }

  /**
   * What character to use for decimal separators.
   */
  private static final char decimalSeparator = '.';

  private static final char escapeChar = "\\".charAt(0);

  /**
   * What character to use for minus sign (negative values).
   */
  private static final char minusSign = '-';

  /**
   * Actual position in expression string.
   */
  private int pos = 0;

  /**
   * The original input expression.
   */
  private String input;
  /**
   * The previous token or <code>null</code> if none.
   */
  private Token previousToken;

  /**
   * Creates a new tokenizer for an expression.
   * 
   * @param input
   *          The expression string.
   */
  public Tokenizer(String input) {
    this.input = input;
  }

  @Override
  public boolean hasNext() {
    return (pos < input.length());
  }

  /**
   * Peek at the next character, without advancing the iterator.
   * 
   * @return The next character or character 0, if at end of string.
   */
  private char peekNextChar() {
    if (pos < (input.length() - 1)) {
      return input.charAt(pos + 1);
    } else {
      return 0;
    }
  }

  @Override
  public Token next() {
    StringBuilder token = new StringBuilder();
    if (pos >= input.length()) {
      return previousToken = null;
    }
    char ch = input.charAt(pos);
    char prevChar = 0;
    while (isWhitespace(ch) && pos < input.length()) {
      ch = input.charAt(++pos);
    }
    Token tkn = new Token();
    tkn.setPos(pos);
    if (Character.isDigit(ch)) {
      while ((Character.isDigit(ch) || ch == decimalSeparator) && (pos < input.length())) {
        token.append(input.charAt(pos++));
        ch = pos == input.length() ? 0 : input.charAt(pos);
      }
    } else if (ch == minusSign && Character.isDigit(peekNextChar())
            && (previousToken == null || "(".equals(previousToken.getToken()) || ",".equals(previousToken.getToken())
                    || ExpressionEngine.isOperator(previousToken.getToken()))) {
      token.append(minusSign);
      pos++;
      token.append(next());
    } else if (Character.isLetter(ch) || (ch == '_') || (ch == '$')) {
      while ((Character.isLetter(ch) || Character.isDigit(ch) || (ch == '_') || (ch == '$')) && (pos < input.length())) {
        token.append(input.charAt(pos++));
        ch = pos == input.length() ? 0 : input.charAt(pos);
      }
    } else if (ch == '\'') {
      token.append(ch);
      if (pos + 1 >= input.length()) {
        throw new ExpressionException("Open quote at position " + pos + " of expression [" + input + "]");
      }
      ch = input.charAt(++pos);
      while ((ch != '\'' || prevChar == escapeChar) && pos < input.length()) {
        ch = input.charAt(pos);
        if (ch == escapeChar && pos + 1 < input.length() && input.charAt(pos + 1) == '\'') {
          // ignore the escape char
        } else {
          token.append(ch);
        }
        pos++;
        prevChar = ch;
        ch = pos == input.length() ? 0 : input.charAt(pos);
      }
      if (ch == '\'') {
        token.append(ch);
        pos++;
      }
    } else if (ch == '#' && peekNextChar() == '{') {
      token.append(ch);
      ch = input.charAt(++pos);
      while (ch != '}' && pos < input.length()) {
        ch = input.charAt(pos);
        token.append(ch);
        pos++;
        prevChar = ch;
        ch = pos == input.length() ? 0 : input.charAt(pos);
      }
      if (ch == '}') {
        token.append(ch);
        pos++;
      }
    } else if (ch == '(' || ch == ')' || ch == ',' || ch == '?' || ch == ':') {
      token.append(ch);
      pos++;
    } else {
      while (!Character.isLetter(ch) && !Character.isDigit(ch) && ch != '_' && !isWhitespace(ch) && ch != '('
              && ch != ')' && ch != ',' && ch != '\'' && ch != '#' && ch != '$'
              && (pos < input.length())) {
        token.append(input.charAt(pos));
        pos++;
        ch = pos == input.length() ? 0 : input.charAt(pos);
        if (ch == minusSign) {
          break;
        }
      }
      if (!ExpressionEngine.isOperator(token.toString())) {
        throw new ExpressionException("Unknown operator '" + token + "' at position " + (pos - token.length() + 1)
                + " of expression [" + input + "]");
      }
    }
    tkn.setToken(token.toString());
    return previousToken = tkn;
  }

  private boolean isWhitespace(char ch) {
    return ' ' == ch || '\t' == ch || '\n' == ch || '\f' == ch || '\r' == ch;
  }

  @Override
  public void remove() {
    throw new ExpressionException("remove() not supported");
  }

  /**
   * Get the actual character position in the string.
   * 
   * @return The actual character position.
   */
  public int getPos() {
    return pos;
  }

}
