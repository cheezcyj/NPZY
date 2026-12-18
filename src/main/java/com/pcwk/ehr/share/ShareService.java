package com.pcwk.ehr.share;

public interface ShareService {
    ShareVO findOwned(String member, Long historyId);
    String create(String member, long historyId);
    void revoke(String member, long historyId);
    ShareVO shared(String token);
}
