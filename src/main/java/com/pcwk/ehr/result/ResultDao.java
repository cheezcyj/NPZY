package com.pcwk.ehr.result;

import java.util.List;

public interface ResultDao {
    ResultVO lockProfile(String id);
    ResultVO guestProfile(ResultVO input);
    ResultVO findSaved(ResultVO key);
    List<FortuneLine> dailyLines(ResultVO profile);
    List<FortuneLine> savedLines(long historyId);
    void save(ResultVO reading);
}
