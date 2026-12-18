package com.pcwk.ehr.admin;

public class AdminFortunesRow {
    private Long seq;
    private int type;
    private String luck;
    private long rowVersion;

    public Long getSeq() { return seq; }
    public void setSeq(Long seq) { this.seq = seq; }
    public int getType() { return type; }
    public void setType(int type) { this.type = type; }
    public String getLuck() { return luck; }
    public void setLuck(String luck) { this.luck = luck; }
    public long getRowVersion() { return rowVersion; }
    public void setRowVersion(long rowVersion) { this.rowVersion = rowVersion; }
}
