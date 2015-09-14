package com.linkeo.si.gestusr.utils;


import org.quartz.Trigger;
import org.quartz.listeners.SchedulerListenerSupport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashSet;
import java.util.Set;

public class SchedulerListener extends SchedulerListenerSupport {
	private static final Set<String> pausedJobsList = new HashSet<>();

    protected Logger log = LoggerFactory.getLogger(this.getClass());

	@Override
	public void jobUnscheduled(String triggerName, String triggerGroup) {
		super.jobUnscheduled(triggerName, triggerGroup);
		if (log.isDebugEnabled()){
		log.debug("Unscheduled trigger " + triggerName);
		}
	}

	@Override
	public void jobScheduled(Trigger trigger) {
		super.jobScheduled(trigger);
		if (log.isDebugEnabled()){
			log.debug("Scheduled trigger " + trigger.getName());
		}
	}

	@Override
	public void schedulerShutdown() {
		if (log.isDebugEnabled()){
			log.debug("Shutting scheduler down...");
		}
		super.schedulerShutdown();
		if (log.isDebugEnabled()){
			log.debug("Scheduler shut down");
		}
	}

	@Override
	public void triggersPaused(String triggerName, String triggerGroup) {
		super.triggersPaused(triggerName, triggerGroup);
		if (log.isDebugEnabled()){
			log.debug("Paused trigger " + triggerName);
		}
	}

	@Override
	public void triggersResumed(String triggerName, String triggerGroup) {
		super.triggersResumed(triggerName, triggerGroup);
		if (log.isDebugEnabled()){
			log.debug("Resumed trigger " + triggerName);
		}
	}

	@Override
	public void jobsPaused(String jobName, String jobGroup) {
		super.jobsPaused(jobName, jobGroup);

		synchronized(pausedJobsList) {
			pausedJobsList.add(jobGroup + "." + jobName);
		}
		if (log.isDebugEnabled()){
			log.debug("Paused job " + jobName);
		}
	}

	@Override
	public void jobsResumed(String jobName, String jobGroup) {
		super.jobsResumed(jobName, jobGroup);

		synchronized(pausedJobsList) {
			pausedJobsList.remove(jobGroup + "." + jobName);
		}
		if (log.isDebugEnabled()){
			log.debug("Resumed job " + jobName);
		}
	}

	public static boolean isPausedJob(String jobName, String jobGroup) {
		boolean res = false;
		synchronized(pausedJobsList) {
			res = pausedJobsList.contains(jobGroup + "." + jobName);
		}
		return res;
	}
}
