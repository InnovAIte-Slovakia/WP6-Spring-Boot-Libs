package com.gratex.bl.util;

public class ModelModificationOption {
    boolean allFieldsOptionals;
    boolean noInputRules;
    boolean noInputValidations;
    boolean noSaveRules;
    boolean noSaveValidations;
    boolean noPermissions;

    public ModelModificationOption(boolean allFieldsOptionals, boolean noInputRules, boolean noInputValidations, boolean noSaveRules, boolean noSaveValidations, boolean noPermissions) {
        this.allFieldsOptionals = allFieldsOptionals;
        this.noInputRules = noInputRules;
        this.noInputValidations = noInputValidations;
        this.noSaveRules = noSaveRules;
        this.noSaveValidations = noSaveValidations;
        this.noPermissions = noPermissions;
    }

    public boolean allFieldsOptionals() {
        return allFieldsOptionals;
    }

    public void setAllFieldsOptionals(boolean allFieldsOptionals) {
        this.allFieldsOptionals = allFieldsOptionals;
    }

    public boolean noInputRules() {
        return noInputRules;
    }

    public void setNoInputRules(boolean noInputRules) {
        this.noInputRules = noInputRules;
    }

    public boolean noInputValidations() {
        return noInputValidations;
    }

    public void setNoInputValidations(boolean noInputValidations) {
        this.noInputValidations = noInputValidations;
    }

    public boolean noSaveRules() {
        return noSaveRules;
    }

    public void setNoSaveRules(boolean noSaveRules) {
        this.noSaveRules = noSaveRules;
    }

    public boolean noSaveValidations() {
        return noSaveValidations;
    }

    public void setNoSaveValidations(boolean noSaveValidations) {
        this.noSaveValidations = noSaveValidations;
    }

    public boolean noPermissions() {
        return noPermissions;
    }

    public void setNoPermissions(boolean noPermissions) {
        this.noPermissions = noPermissions;
    }
}
