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

package io.cloudio.shared;

import java.io.Serializable;

public class IOException extends RuntimeException implements Serializable { 
 
  public static final long serialVersionUID = 1L; 
 
  String adminMsg;
  String dataSource;
  boolean sessionExpired;
  String sqlCall;
  String title;
  private String dsFullName;
  private long querySequence;
  boolean isInvalidSession = false;
  boolean isUserError = false;
  boolean isTrustedHtml = false;

  public IOException() {
    super();
  }

  public IOException(String message) {
    super(message);
  }

  public IOException(String title, String message) {
    this(message);
    this.title = title;
  }

  public IOException(String title, String message, String adminMsg) {
    this(title, message);
    this.adminMsg = adminMsg;
  }

  public IOException(String title, String message, String adminMsg,
          Throwable cause) {
    this(message, cause);
    this.title = title;
    this.adminMsg = adminMsg;
  }

  public IOException(String message, Throwable cause) {
    super(message, cause);
  }

  public IOException(Throwable cause) {
    super(cause);
  }
  
  public IOException(String title, String message, boolean isTrustedHtml){
    this(title, message);
    this.isTrustedHtml = isTrustedHtml;
  }

  public String getAdminMsg() {
    return adminMsg;
  }

  public String getDataSource() {
    return dataSource;
  }

  public String getSqlCall() {
    return sqlCall;
  }

  public String getTitle() {
    return title;
  }

  public boolean isSessionExpired() {
    return sessionExpired;
  }

  public void setAdminMsg(String adminMsg) {
    this.adminMsg = adminMsg;
  }

  public void setDataSource(String dataSource) {
    this.dataSource = dataSource;
  }

  public void setSessionExpired(boolean sessionExpired) {
    this.sessionExpired = sessionExpired;
  }

  public void setSqlCall(String sqlCall) {
    this.sqlCall = sqlCall;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public String getDsFullName() {
    return dsFullName;
  }

  public void setDsFullName(String dsFullName) {
    this.dsFullName = dsFullName;
  }

  public long getQuerySequence() {
    return querySequence;
  }

  public void setQuerySequenceq(long querySequence) {
    this.querySequence = querySequence;
  }
  
  public boolean isInvalidSession() {
    return isInvalidSession;
  }

  public void setInvalidSession(boolean isInvalidSession) {
    this.isInvalidSession = isInvalidSession;
  }

  public boolean isUserError() {
    return isUserError;
  }

  public void setUserError(boolean isUserError) {
    this.isUserError = isUserError;
  }
  
  public boolean isTrustedHtml() {
    return isTrustedHtml;
  }

  public void setTrustedHtml(boolean isTrustedHtml) {
    this.isTrustedHtml = isTrustedHtml;
  }
}
