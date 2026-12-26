import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.Map;


class MyPanel extends JPanel {
    JLabel l1,l2,l3,l4,l5;

    JLabel labLabel; 
    JComboBox<String> labSub; 
    JComboBox<String> deptCombo;
    JPanel Subject; 
    JButton syncRefresh; 
    JButton prevBtn, nextBtn;

    JButton jb1,jb2,jb3,jb4;
    JTextField tf1,tf2;
    JPasswordField tf3;
    MyPanel() {
        this.setLayout(null);
        this.setPreferredSize(new Dimension(420,420));
        l4 = new JLabel("ADMIN LOGIN");
        l4.setBounds(135,20,150,50);
        l4.setFont(l4.getFont().deriveFont(Font.BOLD));
        l4.setFont(l4.getFont().deriveFont(20f));
        l3 = new JLabel("Password");
        l3.setBounds(130,95,150,30);
        tf3 = new JPasswordField(15);
        tf3.setBounds(130,120,150,30);
        tf3.addActionListener(e -> {
            jb3.doClick(); // enter clicks submit
        });
        jb3 = new JButton("Submit");
        jb3.setBounds(130,170,150,30);
        jb3.setActionCommand("admin_submit");
        jb4 = new JButton("Back to Log in ?");
        jb4.setBounds(130,300,150,25);
        jb4.setBorderPainted(false);
        jb4.setContentAreaFilled(false);
        jb4.setForeground(Color.blue);
        jb4.setActionCommand("back");
        this.add(l3);
        this.add(l4);
        this.add(jb3);
        this.add(tf3);
        this.add(jb4);
    }
    MyPanel(String pname) {
        this.setName(pname);
        this.setLayout(null);
        this.setPreferredSize(new Dimension(420,420));
        tf1 = new JTextField(); // Name
        tf1.setBounds(130,120,170,25);
        tf2 = new JTextField(); // USN
        tf2.setBounds(130,170,170,25);
        l1 = new JLabel("Name");
        l1.setBounds(130,95,150,30);
        l2 = new JLabel("USN");
        l2.setBounds(130,145,150,30);

        tf1.addActionListener(e -> {
            tf2.requestFocusInWindow();
        });

        tf2.addActionListener(e -> {
            if (labSub.isShowing() && !labSub.isPopupVisible()) {
                labSub.requestFocusInWindow();
                labSub.showPopup();
            }
        });


        //Subject = new JPanel(new FlowLayout(FlowLayout.LEFT,5,0));
        Subject = new JPanel(new BorderLayout(0, 12));
        Subject.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JPanel subRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 13, 0));

        // 1. Prev Button
        prevBtn = new JButton("<");
        prevBtn.setMargin(new Insets(0, 5, 0, 5)); // Make button compact
        prevBtn.setActionCommand("prev_sem");
        subRow.add(prevBtn);

        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        topRow.setBorder(BorderFactory.createEmptyBorder(0, 50, 0, 0));
        labLabel = new JLabel("Lab : ");

        labLabel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));


        //
        String USN = tf2.getText();
        AppBackend ab1 = new AppBackend();
        Map<String,String> stuData = ab1.getData(" ", USN.toUpperCase(), "");
        //

        List<String> departments = HelperFunctions.getDepts();
        String dept = stuData.getOrDefault("Department", "ALL");
        deptCombo = new JComboBox<>(departments.toArray(new String[0]));
        deptCombo.setMaximumRowCount(12); // Maximum items displayed before ScrollPane acts 
        deptCombo.setSelectedItem("ALL");
        deptCombo.setPreferredSize(new Dimension(80, 25));
        
        topRow.add(deptCombo);
        topRow.add(labLabel);
        Subject.add(topRow, BorderLayout.NORTH);

        String sem = stuData.getOrDefault("Sem", "1");
        List<String> subjects = HelperFunctions.getSubjects(sem, dept); //AppBackend.configMap.getOrDefault("Subject", new ArrayList<>());
        if (subjects.isEmpty()) subjects.add("No Labs Found");

        labSub = new JComboBox<>(subjects.toArray(new String[0]));
        labSub.setMaximumRowCount(12); // Maximum items displayed before ScrollPane acts 
        labSub.setSelectedIndex(subjects.size()-1);
        labSub.setPreferredSize(new Dimension(170, 25)); 
        subRow.add(labSub);

        final boolean[] isFiltering = {false};
        
        labSub.addPopupMenuListener(new javax.swing.event.PopupMenuListener() {
            @Override
            public void popupMenuWillBecomeVisible(javax.swing.event.PopupMenuEvent e) {
                if (isFiltering[0]) {
                    return;
                }

                String USN = tf2.getText().toUpperCase();
                String lastUSN = (String) tf2.getClientProperty("lastUSN");
                String sem = "1";
                String dept = (String)deptCombo.getSelectedItem();
                
                if (!USN.equals(lastUSN) && !USN.trim().isEmpty()) {
                    AppBackend ab1 = new AppBackend();
                    Map<String,String> stuData = ab1.getData(" ", USN, "");
                    sem = stuData.getOrDefault("Sem", null);
                    dept = stuData.getOrDefault("Department", dept);
                    deptCombo.setSelectedItem(dept);
                    
                    tf2.putClientProperty("lastUSN", USN);
                } else {
                    sem = null;
                }

                if (sem == null) {
                    String currentLabel = labLabel.getText();
                    if (currentLabel.contains("Sem")) {
                        try { 
                            sem = currentLabel.split("(?i)Sem")[1].replaceAll("\\D+", "");
                        } catch (Exception ex) { sem = "1"; }
                    } else {
                        sem = "1";
                    }
                }

                labLabel.setText("Lab (Sem " + sem + ") : ");
                
                List<String> subjects = HelperFunctions.getSubjects(sem, dept);
                if (subjects.size() == 1 && subjects.get(0).equals("OTHERS")) {
                    subjects.add(0, "No Labs Found");
                }
                labSub.setModel(new DefaultComboBoxModel<>(subjects.toArray(new String[0])));
            }
            @Override public void popupMenuWillBecomeInvisible(javax.swing.event.PopupMenuEvent e) {}
            @Override public void popupMenuCanceled(javax.swing.event.PopupMenuEvent e) {}
        });

        // labSub.actionPerformed(ee -> {});
        labSub.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (labSub.isPopupVisible()) {
                    return;
                }
                int code = e.getKeyCode();

                if (code == KeyEvent.VK_ENTER) {
                    jb1.doClick();
                }
            }
        });

        nextBtn = new JButton(">");
        nextBtn.setMargin(new Insets(0, 5, 0, 5));
        nextBtn.setActionCommand("next_sem");
        subRow.add(nextBtn);

        Subject.add(subRow);

        // Subject.setBounds(130, 205, 180, 30);
        Subject.setBounds(80, 205, 340, 120); // fixed width to prevent wrapping

        // Refresh button
        syncRefresh = new JButton("\u27F3");
        syncRefresh.setActionCommand("sync_refresh");
        syncRefresh.setBounds(280,320,50,25);
        this.add(syncRefresh);

        l5 = new JLabel("LOGIN");
        l5.setBounds(155,20,150,50);
        l5.setFont(l5.getFont().deriveFont(Font.BOLD));
        l5.setFont(l5.getFont().deriveFont(30f));
        jb1 = new JButton("Submit");
        jb1.setBounds(130,320,100,25);   // 220 -> 270 -> 290 -> 320
        jb1.setActionCommand("login_submit");
        jb2 = new JButton("Log In as Admin ?");
        jb2.setBounds(130,380,150,25);   // 300 -> 330 -> 350 -> 380
        jb2.setBorderPainted(false);
        jb2.setContentAreaFilled(false);
        jb2.setForeground(Color.blue);
        jb2.setActionCommand("admin_panel");
        this.add(jb1);
        this.add(jb2);
        this.add(tf1);
        this.add(tf2);
        this.add(l1);
        this.add(l2);
        this.add(Subject);
        this.add(l5);
    }
}
