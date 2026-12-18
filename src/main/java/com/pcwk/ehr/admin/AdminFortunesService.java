package com.pcwk.ehr.admin;

import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminFortunesService {
    static final int PAGE_SIZE = 20;
    static final int MAX_BYTES = 4000;
    static final Map<Integer, String> TYPES;
    static {
        Map<Integer, String> labels = new LinkedHashMap<>();
        labels.put(10, "고백운");
        labels.put(20, "데이트운");
        labels.put(30, "상사운");
        labels.put(40, "퇴사운");
        labels.put(50, "투자운");
        TYPES = Collections.unmodifiableMap(labels);
    }

    private static final Pattern NON_WORD = Pattern.compile("[^\\p{L}\\p{N}]+");
    private final AdminFortunesDao dao;

    public AdminFortunesService(AdminFortunesDao dao) {
        this.dao = dao;
    }

    public long count(String query, Integer type) {
        return dao.count(query, type);
    }

    public List<AdminFortunesRow> list(String query, Integer type, long page) {
        return dao.list(query, type, (page - 1) * PAGE_SIZE, PAGE_SIZE);
    }

    public AdminFortunesRow find(long seq) {
        return dao.find(seq);
    }

    // Compare all categories together. Preserve punctuation and case in the displayed reading.
    static String comparisonKey(String value) {
        String text = Normalizer.normalize(value, Normalizer.Form.NFKC).toLowerCase(Locale.ROOT);
        return Normalizer.normalize(NON_WORD.matcher(text).replaceAll(""), Normalizer.Form.NFC);
    }

    static class InvalidReading extends RuntimeException {
        private static final long serialVersionUID = 1L;
        InvalidReading(String message) { super(message); }
    }

    private void prepare(AdminFortunesRow row, String draft) {
        String text = draft == null ? "" : draft.replace("\r\n", "\n").replace('\r', '\n').trim();
        if (text.length() > MAX_BYTES || text.getBytes(StandardCharsets.UTF_8).length > MAX_BYTES) {
            throw new InvalidReading("문구를 4,000바이트 이내로 줄여 주세요.");
        }
        if (text.codePoints().anyMatch(c -> Character.isISOControl(c) && c != '\n' && c != '\t')) {
            throw new InvalidReading("표시할 수 없는 문자가 있어요. 해당 문자를 지우고 다시 입력해 주세요.");
        }
        String key = comparisonKey(text);
        if (key.codePoints().noneMatch(Character::isLetter)) {
            throw new InvalidReading("운세 내용을 문장으로 입력해 주세요.");
        }
        row.setLuck(text);
        dao.lockWrites();
        if (row.getSeq() != null) {
            AdminFortunesRow current = dao.find(row.getSeq());
            if (current == null || current.getRowVersion() != row.getRowVersion()) {
                throw new OptimisticLockingFailureException("Fortune changed");
            }
        }
        for (String existing : dao.otherReadings(row)) {
            if (key.equals(comparisonKey(existing))) {
                throw new InvalidReading("이미 등록된 문구예요. 띄어쓰기나 문장 부호만 다른 문구도 중복으로 봐요.");
            }
        }
    }

    @Transactional
    public void create(Integer type, String draft) {
        if (!TYPES.containsKey(type)) throw new InvalidReading("운세 종류를 선택해 주세요.");
        AdminFortunesRow row = new AdminFortunesRow();
        row.setType(type);
        prepare(row, draft);
        if (dao.insert(row) != 1) throw new DataIntegrityViolationException("Fortune not inserted");
    }

    @Transactional
    public void edit(long seq, long version, String draft) {
        AdminFortunesRow row = new AdminFortunesRow();
        row.setSeq(seq);
        row.setRowVersion(version);
        prepare(row, draft);
        if (dao.update(row) != 1) throw new OptimisticLockingFailureException("Fortune changed");
    }
}
