package io.cloudio.client.data;

import java.util.Date;
import java.util.LinkedList;
import java.util.Queue;

public class StoreQueryCountMonitor {

  Queue<StoreQueryCountMonitor.Job> queue = new LinkedList<StoreQueryCountMonitor.Job>();
  final static int MAX_SIZE = 50;
  final static int MAX_INTERVAL_IN_SECONDS = 60;

  public static class Job {
    long time;

    public Job() {
      this.time = new Date().getTime();
    }

    public long getTime() {
      return this.time;
    }
  }

  public boolean offer(Job c) {
    Job head = null;
    if (queue.size() == MAX_SIZE) {
      head = queue.poll();
    }
    queue.add(c);
    return checkAndShowError(c, head);
  }

  private boolean checkAndShowError(Job c, Job head) {
    if (head != null) {
      // diff in seconds.
      long diff = (c.getTime() - head.getTime()) / 1000;
      if (diff <= MAX_INTERVAL_IN_SECONDS) {
        return false;
      }

    }
    return true;
  }

}
