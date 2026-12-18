import com.pcwk.ehr.login.PasswordHash;
import java.io.Console;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.*;
import java.util.Arrays;
import java.util.Properties;

/** One-time bootstrap for a new local Oracle schema. Never resets an existing account. */
public final class CreateFirstAdmin {
    public static void main(String[] args) throws Exception {
        if (args.length != 1) throw new IllegalArgumentException("Pass the path to the Tomcat database.properties file.");
        Properties props = new Properties();
        try (InputStream input = Files.newInputStream(Paths.get(args[0]))) {
            props.load(input);
        }
        String url = props.getProperty("jdbc.url").trim();
        if (!url.matches("jdbc:oracle:thin:@(//)?(127[.]0[.]0[.]1|localhost):[0-9]{1,5}[:/][A-Za-z0-9_.-]+")) {
            throw new IllegalArgumentException("Local Oracle only.");
        }
        try (Connection db = DriverManager.getConnection(url, props.getProperty("jdbc.username"), props.getProperty("jdbc.password"))) {
            props.clear();
            db.setAutoCommit(false);
            try {
                if (exists(db)) {
                    System.out.println("관리자 계정이 이미 있어요. 변경한 내용이 없어요.");
                    return;
                }
                Console console = System.console();
                if (console == null) throw new IllegalStateException("Open an interactive console.");
                String id = console.readLine("관리자 아이디 (영문 소문자와 숫자 4~32자) > ");
                if (id == null || !id.matches("[a-z0-9]{4,32}")) throw new IllegalArgumentException("Invalid ID.");
                String digest = readDigest(console);
                try (Statement lock = db.createStatement()) {
                    lock.execute("LOCK TABLE npzy_admin IN EXCLUSIVE MODE NOWAIT");
                }
                if (exists(db)) throw new IllegalStateException("An administrator already exists.");
                try (PreparedStatement insert = db.prepareStatement(
                        "INSERT INTO npzy_admin (admin_id, password_hash) VALUES (?, ?)")) {
                    insert.setString(1, id);
                    insert.setString(2, digest);
                    if (insert.executeUpdate() != 1) throw new SQLException();
                }
                db.commit();
                System.out.println("첫 관리자 계정을 만들었어요.");
            } finally {
                db.rollback();
            }
        } catch (SQLException e) {
            System.err.println("Oracle error " + e.getErrorCode());
            System.exit(1);
        }
    }

    private static boolean exists(Connection db) throws SQLException {
        try (Statement s = db.createStatement();
             ResultSet rows = s.executeQuery("SELECT 1 FROM npzy_admin WHERE ROWNUM = 1")) {
            return rows.next();
        }
    }

    private static String readDigest(Console console) {
        char[] first = console.readPassword("새 비밀번호 (12~128자) > ");
        char[] again = null;
        try {
            again = console.readPassword("비밀번호 확인 > ");
            if (first == null || first.length < 12 || first.length > 128 ||
                    !Arrays.equals(first, again) || new String(first).trim().isEmpty()) {
                throw new IllegalArgumentException("Passwords must match and contain 12 to 128 characters.");
            }
            return PasswordHash.hash(new String(first));
        } finally {
            if (first != null) Arrays.fill(first, '\0');
            if (again != null) Arrays.fill(again, '\0');
        }
    }
}
