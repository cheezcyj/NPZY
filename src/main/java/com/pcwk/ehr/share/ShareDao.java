package com.pcwk.ehr.share;

public interface ShareDao {
    ShareVO findOwned(ShareVO key);
    boolean lockOwned(ShareVO key);
    void remove(ShareVO key);
    void create(ShareVO key);
    ShareVO shared(String tokenHash);
}
