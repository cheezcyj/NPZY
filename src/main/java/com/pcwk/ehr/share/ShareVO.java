package com.pcwk.ehr.share;

import com.pcwk.ehr.result.FortuneLine;
import java.util.List;

public class ShareVO {
    private Long historyId;
    private String id;
    private String fortuneDate;
    private String expiresAt;
    private String tokenHash;
    private List<FortuneLine> lines;

    public ShareVO() {}

    public ShareVO(String id, Long historyId) {
        this.id = id;
        this.historyId = historyId;
    }

    public Long getHistoryId() { return historyId; }
    public void setHistoryId(Long historyId) { this.historyId = historyId; }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getFortuneDate() { return fortuneDate; }
    public void setFortuneDate(String fortuneDate) { this.fortuneDate = fortuneDate; }
    public String getExpiresAt() { return expiresAt; }
    public void setExpiresAt(String expiresAt) { this.expiresAt = expiresAt; }
    public String getTokenHash() { return tokenHash; }
    public void setTokenHash(String tokenHash) { this.tokenHash = tokenHash; }
    public List<FortuneLine> getLines() { return lines; }
    public void setLines(List<FortuneLine> lines) { this.lines = lines; }
}
