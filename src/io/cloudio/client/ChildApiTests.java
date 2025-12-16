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
package io.cloudio.client;

import gwt.interop.utils.shared.collections.Array;
import gwt.react.client.api.React;
import gwt.react.client.components.StatelessComponent;
import gwt.react.client.elements.ReactElement;
import gwt.react.client.proptypes.BaseProps;
import gwt.react.client.proptypes.html.CssProps;
import gwt.react.client.proptypes.html.HtmlProps;

import static gwt.react.client.api.GwtReact.castAsReactElement;
import static gwt.react.client.api.React.DOM.br;
import static gwt.react.client.api.React.DOM.div;

class ChildApiTests {
	static StatelessComponent<BaseProps> countChildrenComponent = (props) -> {
		int countChildren = React.Children.count(props.children);

		return div(null, div(null, "There are " + countChildren + " child components"),
				castAsReactElement(props.children), br(null));
	};

	static StatelessComponent<BaseProps> updatePropsOfChildrenComponent = (props) -> {

		Array<ReactElement<?, ?>> newChildren = React.Children.map(props.children, (child) -> {
			HtmlProps propsToMerge = new HtmlProps().style(new CssProps().color("red"));

			return React.cloneElement(child, propsToMerge);
		});

		return div(null, castAsReactElement(newChildren), br(null));
	};

	static StatelessComponent<BaseProps> childArrayTestComponent = (props) -> {
		Array<ReactElement<?, ?>> existingChildren = React.Children.toArray(props.children);

		return div(null, castAsReactElement(existingChildren), br(null));
	};
}