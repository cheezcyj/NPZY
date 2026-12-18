package com.pcwk.ehr.result;

import java.util.List;

/** A dated reading. A guest has no account or history key. */
public class ResultVO {
    private Long historyId;
    private String id;
    private String fortuneDate;
    private String nick;
    private int mbti;
    private int ani;
    private String gender;
    private String mbtiSrc;
    private String aniSrc;
    private List<FortuneLine> lines;

    public Long getHistoryId() { return historyId; }
    public void setHistoryId(Long historyId) { this.historyId = historyId; }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getFortuneDate() { return fortuneDate; }
    public void setFortuneDate(String fortuneDate) { this.fortuneDate = fortuneDate; }
    public String getNick() { return nick; }
    public void setNick(String nick) { this.nick = nick; }
    public int getMbti() { return mbti; }
    public void setMbti(int mbti) { this.mbti = mbti; }
    public int getAni() { return ani; }
    public void setAni(int ani) { this.ani = ani; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getMbtiSrc() { return mbtiSrc; }
    public void setMbtiSrc(String mbtiSrc) { this.mbtiSrc = mbtiSrc; }
    public String getAniSrc() { return aniSrc; }
    public void setAniSrc(String aniSrc) { this.aniSrc = aniSrc; }
    public List<FortuneLine> getLines() { return lines; }
    public void setLines(List<FortuneLine> lines) { this.lines = lines; }
}
