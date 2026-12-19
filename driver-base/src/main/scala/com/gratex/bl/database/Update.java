package com.gratex.bl.database;

import com.mongodb.client.model.UpdateOptions;
import org.bson.conversions.Bson;

public class Update {

    Bson filter;
    Bson update;
    UpdateOptions options;

    public Update(Bson filter, Bson update, UpdateOptions options) {
        this.filter = filter;
        this.update = update;
        this.options = options;
    }

    public Bson getFilter() {
        return filter;
    }

    public Bson getUpdate() {
        return update;
    }

    public UpdateOptions getOptions() {
        return options;
    }
}
