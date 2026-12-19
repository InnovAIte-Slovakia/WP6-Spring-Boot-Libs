package com.mongodb.client.model;

public class RenameCollectionOptions {

    boolean dropTarget = false;

    public RenameCollectionOptions dropTarget(boolean p) {
        dropTarget = p;
        return this;
    }

    public boolean isDropTarget() {
        return dropTarget;
    }

}
