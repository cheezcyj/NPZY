package com.pcwk.ehr.result;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ResultServiceImpl implements ResultService {
    private final ResultDao dao;
    private final Clock clock;

    public ResultServiceImpl(ResultDao dao, Clock clock) {
        this.dao = dao;
        this.clock = clock.withZone(ZoneId.of("Asia/Seoul"));
    }

    @Override
    @Transactional
    public ResultVO today(String memberId) {
        // Serialize the first request of the day for this account only.
        ResultVO profile = dao.lockProfile(memberId);
        if (profile == null) return null;
        profile.setFortuneDate(LocalDate.now(clock).toString());
        ResultVO existing = readSnapshot(profile);
        if (existing != null) return existing;

        chooseLines(profile);
        dao.save(profile);
        return profile;
    }

    @Override
    @Transactional(readOnly = true)
    public ResultVO history(String memberId, long historyId) {
        ResultVO key = new ResultVO();
        key.setId(memberId);
        key.setHistoryId(historyId);
        return readSnapshot(key);
    }

    private ResultVO readSnapshot(ResultVO key) {
        ResultVO reading = dao.findSaved(key);
        if (reading != null) reading.setLines(dao.savedLines(reading.getHistoryId()));
        return reading;
    }

    @Override
    public ResultVO guest(int mbti, String gender, int ani) {
        ResultVO input = new ResultVO();
        input.setMbti(mbti);
        input.setAni(ani);
        ResultVO profile = dao.guestProfile(input);
        if (profile == null) return null;
        profile.setGender(gender);
        profile.setFortuneDate(LocalDate.now(clock).toString());
        chooseLines(profile);
        return profile;
    }

    private void chooseLines(ResultVO profile) {
        List<FortuneLine> lines = dao.dailyLines(profile);
        if (lines.size() != 5) throw new IllegalStateException("Missing fortune categories");
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).getLuck_ty() != (i + 1) * 10 || lines.get(i).getLuck() == null) {
                throw new IllegalStateException("Invalid fortune category");
            }
        }
        profile.setLines(lines);
    }
}
