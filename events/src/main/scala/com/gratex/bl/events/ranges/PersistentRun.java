package com.gratex.bl.events.ranges;

/*
public abstract class PersistentRun implements CronJob {
    final static Logger LOGGER = LoggerFactory.getLogger(PersistentRun.class);

    final BatchStore batchStore;
    final CronJob cronJob;

    public PersistentRun(BatchStore batchStore, CronJob job) {
        Assert.notNull(batchStore, "batchStore is null");

        this.batchStore = batchStore;
        this.cronJob = job;
    }

    public PersistentRun(BatchStore batchStore) {
        this(batchStore, null);
    }


    abstract String on();

    @Override
    public void run() {
        String id = cronId();
        String on = on();

        if(batchStore.check(id, on)){
            return;
        }

        try{
            doRun();
            batchStore.done(id, on);
        }catch (Exception exc){
            LOGGER.error(id+" "+on+" failed", exc);
            batchStore.error(id, on, exc);
        }

    }

    @Override
    public String cronId() {
        if(cronJob != null){
            return cronJob.cronId();
        }else{
            throw new IllegalStateException("Override cronId or provide CronJob");
        }
    }

    @Override
    public TimeZone cronZone() {
        if(cronJob != null){
            return cronJob.cronZone();
        }else{
            throw new IllegalStateException("Override cronZone or provide CronJob");
        }
    }

    @Override
    public String cron(){
        if(cronJob != null){
            return cronJob.cron();
        }else{
            throw new IllegalStateException("Override cron or provide CronJob");
        }
    }

    protected void doRun(){
        if(cronJob != null){
            cronJob.run();
        }else{
            throw new IllegalStateException("Override doRun or provide CronJob");
        }
    }

}
*/
