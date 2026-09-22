import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.text.SimpleDateFormat;
import java.util.Date;

public class SingleLinkedListGUI extends JFrame {

    private final SingleLinkedList list = new SingleLinkedList();

    private final NeonTextField inputField = new NeonTextField(8);
    private final JTextArea logArea = new JTextArea();
    private final JLabel statusLabel = new JLabel("Status: siap. Yuk mulai dengan menambah gerbong pertama!");
    private final JLabel countLabel = new JLabel("Jumlah node: 0");
    private final TrainTrackPanel trackPanel = new TrainTrackPanel();
    private final JPanel statusBar = new JPanel(new BorderLayout());
    private final HUDPanel hudPanel = new HUDPanel();
    private final MissionManager missionManager;

    private static final Color COLOR_ADD = UITheme.GREEN;
    private static final Color COLOR_DELETE = UITheme.RED;
    private static final Color COLOR_SEARCH = UITheme.PURPLE;
    private static final Color COLOR_NEUTRAL = UITheme.CYAN;
    private static final Color BG_MAIN = UITheme.BG;
    private static final SimpleDateFormat TIME_FMT = new SimpleDateFormat("HH:mm:ss");

    public SingleLinkedListGUI() {
        this(new MissionManager(), Mission.mvpMissions().get(0));
    }

    public SingleLinkedListGUI(MissionManager missionManager, Mission mission) {
        super("Single Linked List - Visualisasi Kereta");
        this.missionManager = missionManager;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(0, 0));
        setSize(1120, 780);
        setMinimumSize(new Dimension(860, 640));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_MAIN);
        UIManager.put("ScrollBar.width", 10);

        add(buildHeaderPanel(), BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        getRootPane().setDefaultButton(null);
        inputField.addActionListener(e -> tambahBelakang());

        refreshView();
        missionManager.start(mission, hudPanel);
    }

    // ---------- HEADER ----------

    private JPanel buildHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.BG);
        header.setBorder(new EmptyBorder(24, 30, 22, 30));

        JLabel eyebrow = new JLabel("DATA STRUCTURE / 01");
        eyebrow.setFont(UITheme.LABEL);
        eyebrow.setForeground(UITheme.CYAN);

        JLabel title = new JLabel("Single Linked List");
        title.setFont(UITheme.TITLE_BOLD);
        title.setForeground(UITheme.TEXT);

        JLabel subtitle = new JLabel(
            "A live train-track interface for understanding pointer relationships.");
        subtitle.setFont(UITheme.BODY);
        subtitle.setForeground(UITheme.MUTED);

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.add(eyebrow);
        textPanel.add(Box.createVerticalStrut(3));
        textPanel.add(title);
        textPanel.add(Box.createVerticalStrut(4));
        textPanel.add(subtitle);

        JLabel liveBadge = new JLabel("●  LIVE VISUALIZER  ");
        liveBadge.setFont(UITheme.LABEL);
        liveBadge.setForeground(UITheme.GREEN);
        liveBadge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.withAlpha(UITheme.GREEN, 100), 1),
                new EmptyBorder(8, 10, 8, 10)));
        Timer liveTimer = AnimationUtil.timer(50, event -> {
            double pulse = AnimationUtil.pulse(System.nanoTime() / 300_000_000.0);
            liveBadge.setForeground(UITheme.withAlpha(UITheme.GREEN, 130 + (int) (pulse * 125)));
        });
        liveTimer.start();

        header.add(textPanel, BorderLayout.WEST);
        header.add(liveBadge, BorderLayout.EAST);
        return header;
    }

    // ---------- CENTER: visual + input + legend + log ----------

    private JPanel buildCenterPanel() {
        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setBackground(BG_MAIN);
        center.setBorder(new EmptyBorder(0, 24, 18, 24));

        center.add(buildVisualPanel(), BorderLayout.NORTH);
        center.add(buildLowerPanel(), BorderLayout.CENTER);
        return center;
    }

    private JPanel buildVisualPanel() {
        JPanel wrap = new JPanel(new BorderLayout(0, 8));
        wrap.setBackground(BG_MAIN);

        trackPanel.setBackground(UITheme.PANEL);
        JScrollPane scroll = new JScrollPane(trackPanel);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
        scroll.setPreferredSize(new Dimension(100, 270));
        scroll.getViewport().setBackground(UITheme.PANEL);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getHorizontalScrollBar().setUI(new DarkScrollBarUI());

        JPanel overlay = new JPanel();
        overlay.setOpaque(false);
        overlay.setLayout(new OverlayLayout(overlay));
        hudPanel.setAlignmentX(0.0f);
        hudPanel.setAlignmentY(0.0f);
        overlay.add(scroll);
        overlay.add(hudPanel);
        wrap.add(overlay, BorderLayout.CENTER);
        wrap.add(buildLegendPanel(), BorderLayout.SOUTH);
        return wrap;
    }

    private JPanel buildLegendPanel() {
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 6));
        legend.setBackground(BG_MAIN);
        legend.add(legendItem(UITheme.CYAN, "NODE / DATA"));
        legend.add(legendItem(UITheme.PURPLE, "NEXT / POINTER"));
        legend.add(legendItem(UITheme.GREEN, "HEAD / START"));
        legend.add(legendItem(UITheme.MUTED, "NULL / END"));
        return legend;
    }

    private JPanel legendItem(Color c, String text) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 4));
        item.setOpaque(false);
        item.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER),
                new EmptyBorder(0, 5, 0, 8)));
        JPanel swatch = new JPanel();
        swatch.setPreferredSize(new Dimension(8, 8));
        swatch.setBackground(c);
        swatch.setBorder(BorderFactory.createLineBorder(c));
        JLabel label = new JLabel(text);
        label.setFont(UITheme.LABEL);
        label.setForeground(UITheme.MUTED);
        item.add(swatch);
        item.add(label);
        return item;
    }

    private JPanel buildLowerPanel() {
        JPanel lower = new JPanel(new BorderLayout(14, 0));
        lower.setBackground(BG_MAIN);
        lower.add(buildInputPanel(), BorderLayout.NORTH);
        lower.add(buildLogPanel(), BorderLayout.CENTER);
        return lower;
    }

    // ---------- INPUT + TOMBOL ----------

    private JPanel buildInputPanel() {
        GlassPanel outer = new GlassPanel(18);
        outer.setLayout(new BorderLayout(0, 14));
        outer.setBorder(new EmptyBorder(20, 22, 20, 22));

        JPanel inputRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        inputRow.setOpaque(false);
        JLabel lbl = new JLabel("INPUT VALUE");
        lbl.setFont(UITheme.LABEL);
        lbl.setForeground(UITheme.MUTED);
        inputField.setPreferredSize(new Dimension(140, 34));
        countLabel.setFont(UITheme.LABEL);
        countLabel.setForeground(UITheme.CYAN);
        countLabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.withAlpha(UITheme.CYAN, 90), 1),
            new EmptyBorder(6, 9, 6, 9)));

        inputRow.add(lbl);
        inputRow.add(inputField);
        inputRow.add(Box.createHorizontalStrut(20));
        inputRow.add(countLabel);

        JLabel hint = new JLabel("ENTER  /  APPEND");
        hint.setFont(UITheme.LABEL);
        hint.setForeground(UITheme.MUTED);
        inputRow.add(Box.createHorizontalStrut(14));
        inputRow.add(hint);

        JPanel btnRow = new JPanel(new GridLayout(2, 3, 8, 8));
        btnRow.setOpaque(false);

        btnRow.add(styledButton("Tambah depan", COLOR_ADD, e -> tambahDepan()));
        btnRow.add(styledButton("Tambah belakang", COLOR_ADD, e -> tambahBelakang()));
        btnRow.add(styledButton("Cari node", COLOR_SEARCH, e -> cari()));
        btnRow.add(styledButton("Hapus depan", COLOR_DELETE, e -> hapusDepan()));
        btnRow.add(styledButton("Hapus nilai", COLOR_DELETE, e -> hapusNilai()));
        btnRow.add(styledButton("Refresh", COLOR_NEUTRAL, e -> refreshView()));

        outer.add(inputRow, BorderLayout.NORTH);
        outer.add(btnRow, BorderLayout.CENTER);
        return outer;
    }

    private JButton styledButton(String text, Color color, java.util.function.Consumer<ActionEvent> onClick) {
        JButton btn = new NeonButton(text, color);
        btn.addActionListener(onClick::accept);
        return btn;
    }

    // ---------- LOG OPERASI ----------

    private JPanel buildLogPanel() {
        GlassPanel panel = new GlassPanel(18);
        panel.setLayout(new BorderLayout());
        panel.setBorder(new EmptyBorder(18, 20, 16, 20));

        logArea.setEditable(false);
        logArea.setFont(UITheme.BODY);
        logArea.setForeground(UITheme.MONO_TEXT);
        logArea.setCaretColor(UITheme.CYAN);
        logArea.setBackground(UITheme.BG);
        logArea.setBorder(new EmptyBorder(8, 8, 8, 8));

        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        scroll.getVerticalScrollBar().setUI(new DarkScrollBarUI());
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private void log(String message) {
        String time = TIME_FMT.format(new Date());
        logArea.insert("[" + time + "] " + message + "\n", 0);
        logArea.setCaretPosition(0);
    }

    // ---------- STATUS BAR ----------

    private JPanel buildStatusBar() {
        JPanel bar = statusBar;
        bar.setBackground(UITheme.PANEL);
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 4, 0, 0, UITheme.CYAN),
            new EmptyBorder(10, 18, 10, 18)));
        statusLabel.setFont(UITheme.BODY);
        statusLabel.setForeground(UITheme.MUTED);
        bar.add(statusLabel, BorderLayout.WEST);
        return bar;
    }

    private void setStatus(String text, Color color) {
        statusLabel.setText("Status: " + text);
        statusLabel.setForeground(color);
        statusBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, color),
                new EmptyBorder(10, 18, 10, 18)));
    }

    // ---------- AKSI ----------

    private Integer ambilInput() {
        String teks = inputField.getText().trim();
        if (teks.isEmpty()) {
            setStatus("masukkan nilai terlebih dahulu", COLOR_DELETE);
            return null;
        }
        try {
            return Integer.parseInt(teks);
        } catch (NumberFormatException ex) {
            setStatus("nilai harus berupa angka bulat", COLOR_DELETE);
            return null;
        }
    }

    private void tambahDepan() {
        Integer nilai = ambilInput();
        if (nilai == null) {
            return;
        }
        list.tambahDepan(nilai);
        setStatus(nilai + " ditambahkan sebagai gerbong paling depan (HEAD baru)", COLOR_ADD);
        log("tambahDepan(" + nilai + ") -> gerbong baru jadi HEAD");
        refreshView(0, -1);
        missionManager.onOperation(MissionManager.Operation.TAMBAH_DEPAN, nilai, true, list.keList().size());
        trackPanel.setHighlight(0, "baru!");
        inputField.setText("");
        inputField.requestFocusInWindow();
    }

    private void tambahBelakang() {
        Integer nilai = ambilInput();
        if (nilai == null) {
            return;
        }
        list.tambahBelakang(nilai);
        setStatus(nilai + " ditambahkan di ujung belakang rangkaian", COLOR_ADD);
        log("tambahBelakang(" + nilai + ") -> disambung di ekor kereta");
        int newIndex = list.keList().size() - 1;
        refreshView(newIndex, 1);
        missionManager.onOperation(MissionManager.Operation.TAMBAH_BELAKANG, nilai, true, list.keList().size());
        trackPanel.setHighlight(newIndex, "baru!");
        inputField.setText("");
        inputField.requestFocusInWindow();
    }

    private void hapusDepan() {
        boolean berhasil = list.hapusDepan();
        if (berhasil) {
            setStatus("gerbong paling depan dilepas, HEAD pindah ke gerbong berikutnya", COLOR_DELETE);
            log("hapusDepan() -> berhasil");
        } else {
            setStatus("list masih kosong, tidak ada yang dihapus", COLOR_DELETE);
            log("hapusDepan() -> gagal, list kosong");
        }
        refreshView();
        missionManager.onOperation(MissionManager.Operation.HAPUS_DEPAN, 0, berhasil, list.keList().size());
    }

    private void hapusNilai() {
        Integer nilai = ambilInput();
        if (nilai == null) {
            return;
        }
        boolean berhasil = list.hapusNilai(nilai);
        if (berhasil) {
            setStatus(nilai + " berhasil dihapus dari rangkaian", COLOR_DELETE);
            log("hapusNilai(" + nilai + ") -> berhasil, gerbong dilepas & disambung ulang");
        } else {
            setStatus(nilai + " tidak ditemukan di list", COLOR_DELETE);
            log("hapusNilai(" + nilai + ") -> gagal, nilai tidak ditemukan");
        }
        refreshView();
        missionManager.onOperation(MissionManager.Operation.HAPUS_NILAI, nilai, berhasil, list.keList().size());
    }

    private void cari() {
        Integer nilai = ambilInput();
        if (nilai == null) {
            return;
        }
        int posisi = list.cari(nilai);
        if (posisi == -1) {
            setStatus(nilai + " tidak ditemukan", COLOR_DELETE);
            log("cari(" + nilai + ") -> tidak ditemukan");
            trackPanel.clearHighlight();
            missionManager.onOperation(MissionManager.Operation.CARI, nilai, false, list.keList().size());
        } else {
            setStatus(nilai + " ditemukan di gerbong ke-" + posisi + " (index " + (posisi - 1) + ")", COLOR_SEARCH);
            log("cari(" + nilai + ") -> ditemukan di posisi " + posisi);
            trackPanel.setHighlight(posisi - 1, "ditemukan!");
            missionManager.onOperation(MissionManager.Operation.CARI, nilai, true, list.keList().size());
        }
    }

    private void refreshView() {
        trackPanel.setData(list.keList());
        countLabel.setText("Jumlah node: " + list.keList().size());
        trackPanel.revalidate();
        trackPanel.repaint();
    }

    private void refreshView(int animatedIndex, int direction) {
        trackPanel.setData(list.keList(), animatedIndex, direction);
        countLabel.setText("Jumlah node: " + list.keList().size());
        trackPanel.revalidate();
        trackPanel.repaint();
    }
}
