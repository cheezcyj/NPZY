package com.pcwk.ehr.admin;

/** Member management only needs the public-facing name, status and activity totals. */
public class AdminMembersRow {
    private String id;
    private String nickname;
    private String accountStatus;
    private String joinedDate;
    private long sessionVersion;
    private long historyCount;
    private String latestDate;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getAccountStatus() { return accountStatus; }
    public void setAccountStatus(String accountStatus) { this.accountStatus = accountStatus; }
    public String getJoinedDate() { return joinedDate; }
    public void setJoinedDate(String joinedDate) { this.joinedDate = joinedDate; }
    public long getSessionVersion() { return sessionVersion; }
    public void setSessionVersion(long sessionVersion) { this.sessionVersion = sessionVersion; }
    public long getHistoryCount() { return historyCount; }
    public void setHistoryCount(long historyCount) { this.historyCount = historyCount; }
    public String getLatestDate() { return latestDate; }
    public void setLatestDate(String latestDate) { this.latestDate = latestDate; }
}
