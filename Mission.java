import java.util.Arrays;
import java.util.List;

public class Mission {
    public enum ObjectiveType { TAMBAH_DEPAN, TAMBAH_BELAKANG, HAPUS_DEPAN, CARI_NILAI, JUMLAH_GERBONG }

    private final String id;
    private final int chapterNumber;
    private final int levelNumber;
    private final String title;
    private final String briefingText;
    private final ObjectiveType objectiveType;
    private final int targetValue;
    private final int timeLimitSeconds;
    private final int maxOptimalOperations;
    private final int objectiveTarget;

    public Mission(String id, int chapterNumber, int levelNumber, String title, String briefingText,
                   ObjectiveType objectiveType, int targetValue, int timeLimitSeconds,
                   int maxOptimalOperations, int objectiveTarget) {
        this.id = id;
        this.chapterNumber = chapterNumber;
        this.levelNumber = levelNumber;
        this.title = title;
        this.briefingText = briefingText;
        this.objectiveType = objectiveType;
        this.targetValue = targetValue;
        this.timeLimitSeconds = timeLimitSeconds;
        this.maxOptimalOperations = maxOptimalOperations;
        this.objectiveTarget = objectiveTarget;
    }

    public String objectiveText() {
        return switch (objectiveType) {
            case TAMBAH_DEPAN -> "Tambahkan " + objectiveTarget + " gerbong ke depan";
            case TAMBAH_BELAKANG -> "Sambungkan " + objectiveTarget + " gerbong ke belakang";
            case HAPUS_DEPAN -> "Hapus gerbong paling depan " + objectiveTarget + " kali";
            case CARI_NILAI -> "Temukan node bernilai " + targetValue;
            case JUMLAH_GERBONG -> "Bangun rangkaian sepanjang " + objectiveTarget + " gerbong";
        };
    }

    public String getId() { return id; }
    public int getChapterNumber() { return chapterNumber; }
    public int getLevelNumber() { return levelNumber; }
    public String getTitle() { return title; }
    public String getBriefingText() { return briefingText; }
    public ObjectiveType getObjectiveType() { return objectiveType; }
    public int getTargetValue() { return targetValue; }
    public int getTimeLimitSeconds() { return timeLimitSeconds; }
    public int getMaxOptimalOperations() { return maxOptimalOperations; }
    public int getObjectiveTarget() { return objectiveTarget; }

    public static List<Mission> mvpMissions() {
        return Arrays.asList(
            new Mission("c1-l1", 1, 1, "First Dispatch", "Kirim gerbong pertama dari HEAD. Pelajari bahwa tambahDepan membuat node baru menjadi kepala rangkaian.", ObjectiveType.TAMBAH_DEPAN, 0, 0, 3, 3),
            new Mission("c1-l2", 1, 2, "Rear Coupling", "Sambungkan gerbong dari ekor. Pointer next harus tetap menunjuk ke NULL di ujung rel.", ObjectiveType.TAMBAH_BELAKANG, 0, 0, 3, 3),
            new Mission("c1-l3", 1, 3, "Build The Line", "Campur strategi depan dan belakang untuk membangun rangkaian tiga gerbong.", ObjectiveType.JUMLAH_GERBONG, 0, 0, 4, 3),
            new Mission("c2-l1", 2, 1, "Release The Head", "Lepaskan gerbong paling depan. HEAD akan berpindah ke node berikutnya.", ObjectiveType.HAPUS_DEPAN, 0, 0, 2, 1),
            new Mission("c2-l2", 2, 2, "Empty Track Warning", "Coba pahami bahaya menghapus dari list kosong. Hantu NullPointer menjaga aturan ini.", ObjectiveType.HAPUS_DEPAN, 0, 0, 1, 1),
            new Mission("c2-l3", 2, 3, "Timed Repair", "Bangun dua gerbong lalu lepaskan HEAD sebelum waktu habis.", ObjectiveType.HAPUS_DEPAN, 0, 30, 4, 1)
        );
    }
}
