package com.pcwk.ehr.result;

public interface ResultService {
    ResultVO today(String memberId);
    ResultVO history(String memberId, long historyId);
    ResultVO guest(int mbti, String gender, int ani);
}
