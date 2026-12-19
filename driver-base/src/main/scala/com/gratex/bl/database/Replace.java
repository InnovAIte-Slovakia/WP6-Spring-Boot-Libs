package com.gratex.bl.database;

import com.mongodb.client.model.ReplaceOptions;
import org.bson.Document;
import org.bson.conversions.Bson;

public class Replace {

    final Bson filter;
    final Document replacement;
    final ReplaceOptions options;

    public Replace(Bson filter, Document replacement, ReplaceOptions options) {
        this.filter = filter;
        this.replacement = replacement;
        this.options = options;
    }

    public Bson getFilter() {
        return filter;
    }

    public Document getReplacement() {
        return replacement;
    }

    public ReplaceOptions getOptions() {
        return options;
    }
}
