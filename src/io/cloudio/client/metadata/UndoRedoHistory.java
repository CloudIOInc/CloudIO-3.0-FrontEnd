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

package io.cloudio.client.metadata;

import io.cloudio.client.immutablejs.ListForEachCallback;
import jsinterop.annotations.JsType;

@JsType(namespace = "iogwt")
public class UndoRedoHistory<T> {

  int _maxSize;
  int _current;
  int _tail;
  int _head;
  Object[] _history;

  public UndoRedoHistory(int maxSize) {
    this._maxSize = maxSize;
    this._current = -1;
    this._tail = -1;
    this._head = -1;
    this._history = new Object[this._maxSize];
  }

  private boolean _isFull() {
    return ((this._tail == 0 && this._head == this._maxSize - 1) ||
            this._head == this._tail - 1);
  }

  public void add(T obj) {
    // Console.log("adding in undo history");
    if (this._current == -1) {
      this._current = 0;
      this._tail = 0;
      this._head = 0;
    } else {
      if (this._current != this._head) {
        // in the middle of undo/redo
        this._head = this._current;
      }
      if (this._isFull()) {
        // move the tail if full
        this._tail = (this._tail + 1) % this._maxSize;
      }
      this._current = (this._current + 1) % this._maxSize;
      this._head = this._current;
    }
    this._history[this._current] = obj;
  }

  public void save() {
    T current = current();
    this._current = -1;
    this._tail = -1;
    this._head = -1;
    add(current);
  }

  public int size() {
    if (this._head == -1) {
      return 0;
    }
    return this._head >= this._tail
            ? this._head - this._tail + 1
            : this._head + 1 + this._maxSize - this._tail;
  }

  public boolean canUndo() {
    if (this._current == -1 || this._current == this._tail) {
      // nothing to undo
      return false;
    }
    return true;
  }

  public T undo() {
    if (!this.canUndo()) {
      // nothing to undo
      return null;
    }
    if (this._current == 0) {
      this._current = this._maxSize;
    }
    this._current -= 1;
    return (T) this._history[this._current];
  }

  public T current() {
    if (this._current == -1) {
      return null;
    }
    return (T) this._history[this._current];
  }

  public boolean canRedo() {
    if (this._current == -1 || this._current == this._head) {
      // nothing to undo
      return false;
    }
    return true;
  }

  public T redo() {
    if (!this.canRedo()) {
      return null;
    }
    this._current = (this._current + 1) % this._maxSize;
    return (T) this._history[this._current];
  }

  public T head() {
    if (this._current == -1) {
      return null;
    }
    return (T) this._history[this._head];
  }

  public T tail() {
    if (this._current == -1) {
      return null;
    }
    return (T) this._history[this._tail];
  }

  public void forEach(ListForEachCallback<T> callback) {
    for (int i = 0; i < this.size(); i++) {
      int idx = (this._tail + i) % this._maxSize;
      callback.forEach((T) this._history[idx], idx);
    }
  }

}
