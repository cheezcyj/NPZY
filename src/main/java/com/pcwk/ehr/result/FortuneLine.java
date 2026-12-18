package com.pcwk.ehr.result;

public class FortuneLine {
    private Long seq;
    private int luck_ty;
    private String luck;

    public Long getSeq() { return seq; }
    public void setSeq(Long seq) { this.seq = seq; }
    public int getLuck_ty() { return luck_ty; }
    public void setLuck_ty(int luckType) { this.luck_ty = luckType; }
    public String getLuck() { return luck; }
    public void setLuck(String luck) { this.luck = luck; }
}
