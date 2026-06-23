package cyber;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension; 
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import edu.rutgers.cs112.LL.LLNode;

public class Driver {

    private Timer actionTimer; // Java swing timer. we use a singular timer to only allow one action at a time (in case of infinte loops)

    private static final int TIMEOUT = 10 * 1000; // 10 seconds
    private static final String path = "input/";

    private static final int WIDTH = 650;
    private static final int HEIGHT = 500;

    private CyberCrimeDatabase cyberCrimeInvestigation;

    private JFrame display;
    private JPanel mainPanel;
    private HackerDatabase hackerPanel;

    // "Combine Hackers" combo boxes
    private JComboBox<String> hacker1;
    private JComboBox<String> hacker2;

    private JComboBox<String> osBox;

    public Driver() {
        display = new JFrame(); 
        display.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout()); 
 
        runStudentCode(() -> {
            cyberCrimeInvestigation = new CyberCrimeDatabase();
        });
 
        JPanel inputPanel = createInputPanel();
        hackerPanel = new HackerDatabase();
        hackerPanel.setPreferredSize(new Dimension(WIDTH, HEIGHT));

        JPanel buttonPanel = createButtonPanel();

        mainPanel.add(inputPanel, BorderLayout.NORTH);
        mainPanel.add(hackerPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        display.add(mainPanel);  
        display.pack();
        display.setVisible(true);
    }
 
    public void refreshDriver() { 
        hacker1.removeAllItems();
        hacker2.removeAllItems();
        for (LLNode<Hacker> node : cyberCrimeInvestigation.getHackerDatabase()) {
            while (node != null) {
                if (node.getData() != null) {
                    hacker1.addItem(node.getData().getName());
                    hacker2.addItem(node.getData().getName());
                }
                node = node.getNext();
            }
        }
 
        osBox.removeAllItems(); 
        for (String s : getOSs(cyberCrimeInvestigation.getHackerDatabase())) {
            osBox.addItem(s);
        }

        hackerPanel.updatePanel();
        hackerPanel.revalidate();
        hackerPanel.repaint();
        display.revalidate();
        display.repaint();
    }

    private JPanel createButtonPanel() {
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(new BoxLayout(inputPanel, BoxLayout.Y_AXIS));
        inputPanel.setBackground(Color.BLACK);
  
               
        
        JPanel mergePanel = new JPanel(); 
        mergePanel.setBackground(Color.BLACK);
        mergePanel.setLayout(new BoxLayout(mergePanel, BoxLayout.X_AXIS));
        hacker1 = new JComboBox<>();
        hacker2 = new JComboBox<>();
        for (LLNode<Hacker> h : cyberCrimeInvestigation.getHackerDatabase()) {
            while (h != null) {
                if (h.getData() != null) {
                    hacker1.addItem(h.getData().getName());
                    hacker2.addItem(h.getData().getName());
                }
                h = h.getNext();
            }
        }
        JButton mergeButton = new JButton("Merge Hackers");
        mergeButton.setBackground(Color.BLACK);
        mergeButton.setForeground(Color.GREEN);
        mergeButton.setFont(new Font("Monospaced", Font.BOLD, 12));
        mergeButton.setBorder(new LineBorder(Color.RED, 2, true));
        mergeButton.addActionListener(e -> {
            runStudentCode(() -> {
                if (hacker1.getSelectedItem() == null || hacker2.getSelectedItem() == null) { 
                    JOptionPane.showMessageDialog(null, "Select both hackers to merge!");
                    return;
                }
                if (((String)(hacker1.getSelectedItem())).equals((String)hacker2.getSelectedItem())) {
                    JOptionPane.showMessageDialog(null, "Cannot merge a hacker into themselves!");
                    return;
                } 
                boolean success = cyberCrimeInvestigation.combineHackers((String)hacker1.getSelectedItem(),(String)hacker2.getSelectedItem());
                if (success && Driver.contains(cyberCrimeInvestigation.getHackerDatabase(), (String)hacker1.getSelectedItem())) {
                    hacker1.removeItem((String)hacker2.getSelectedItem());
                    hacker2.removeItem((String)hacker2.getSelectedItem());
                } else if (success && Driver.contains(cyberCrimeInvestigation.getHackerDatabase(), (String)hacker2.getSelectedItem())) {
                    hacker1.removeItem((String)hacker1.getSelectedItem());
                    hacker2.removeItem((String)hacker1.getSelectedItem());
                }
                refreshDriver();
            });
        });
        mergePanel.add(hacker1);
        mergePanel.add(hacker2);
        mergePanel.add(mergeButton);

        JPanel mostWantedPanel = new JPanel();
        mostWantedPanel.setLayout(new BoxLayout(mostWantedPanel, BoxLayout.X_AXIS));
        JSpinner mostWantedNum = new JSpinner(); 
        mostWantedNum.setModel(new SpinnerNumberModel(10, 10, 50, 1));
        JButton mostWantedButton = new JButton("*** View Most Wanted List ***"); 
        mostWantedButton.addActionListener(e -> {
            JFrame display = new JFrame("[CLASSIFIED] Most Wanted"); 
            
            display.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            display.setSize(400, 500);
            display.setLayout(new BorderLayout());
            
            JPanel mainPanel = new JPanel();
            mainPanel.setLayout(new BorderLayout());
            mainPanel.setBackground(Color.BLACK);
            mainPanel.setBorder(new LineBorder(Color.RED, 3, true));
            
            int val = (int)mostWantedNum.getValue();
            JLabel title = new JLabel(String.format("TOP %d MOST WANTED", val), SwingConstants.CENTER);
            title.setForeground(Color.RED);
            title.setFont(new Font("Monospaced", Font.BOLD, 24));
            mainPanel.add(title, BorderLayout.NORTH);

            StringBuilder sb = new StringBuilder(); 
            int index = 1;
            ArrayList<Hacker> arr = cyberCrimeInvestigation.getNMostWanted(val);
            for (Hacker h : arr) {
                sb.append("Number " + index++ + ": ");
                sb.append(h.toString() + "\n\n");
            }
            
            JTextArea incidentArea = new JTextArea();
            incidentArea.setEditable(false);
            incidentArea.setBackground(Color.BLACK);
            incidentArea.setForeground(Color.GREEN);
            incidentArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            incidentArea.setLineWrap(true);
            incidentArea.setWrapStyleWord(true); 
            incidentArea.setText(sb.toString());
            
            JScrollPane scrollPane = new JScrollPane(incidentArea);
            scrollPane.setPreferredSize(new Dimension(580, 375));
            mainPanel.add(scrollPane, BorderLayout.CENTER);
            
            display.add(mainPanel);
            display.setVisible(true);
        });
   
        mostWantedPanel.add(mostWantedNum);
        mostWantedPanel.add(mostWantedButton); 


        JPanel osPanel = new JPanel();
        osPanel.setLayout(new BoxLayout(osPanel, BoxLayout.X_AXIS));
        osBox = new JComboBox<>();
        for (String s : getOSs(cyberCrimeInvestigation.getHackerDatabase())) {
            osBox.addItem(s);
        }

        JButton osButton = new JButton("View By OS");  
        osButton.addActionListener(e -> {
            String osSelect = (String)osBox.getSelectedItem();
            if (osSelect == null) {
                JOptionPane.showMessageDialog(null, "Select an OS!");
                return;
            }
            JFrame display = new JFrame("[CLASSIFIED] Hackers by OS "); 
            
            display.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            display.setSize(400, 500);
            display.setLayout(new BorderLayout());
            
            JPanel mainPanel = new JPanel();
            mainPanel.setLayout(new BorderLayout());
            mainPanel.setBackground(Color.BLACK);
            mainPanel.setBorder(new LineBorder(Color.RED, 3, true));
             
            JLabel title = new JLabel("OS: " + osSelect, SwingConstants.CENTER);
            title.setForeground(Color.RED);
            title.setFont(new Font("Monospaced", Font.BOLD, 24));
            mainPanel.add(title, BorderLayout.NORTH);

            StringBuilder sb = new StringBuilder();  
            ArrayList<Hacker> arr = cyberCrimeInvestigation.getHackersByOS(osSelect);
            for (Hacker h : arr) { 
                sb.append("Name: " + h.getName() + "\n");
                sb.append("Aliases: " + h.getAliases().toString() + "\n"); 
                sb.append("Num Incidents: " + h.numIncidents() + "\n\n"); 
            }
            
            JTextArea incidentArea = new JTextArea();
            incidentArea.setEditable(false);
            incidentArea.setBackground(Color.BLACK);
            incidentArea.setForeground(Color.GREEN);
            incidentArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            incidentArea.setLineWrap(true);
            incidentArea.setWrapStyleWord(true); 
            incidentArea.setText(sb.toString());
            
            JScrollPane scrollPane = new JScrollPane(incidentArea);
            scrollPane.setPreferredSize(new Dimension(580, 375));
            mainPanel.add(scrollPane, BorderLayout.CENTER);
            
            display.add(mainPanel);
            display.setVisible(true);
        });

        osPanel.add(osBox);
        osPanel.add(osButton);

        // --- Top Risk Hackers panel (uses the weighted risk score instead of raw incident count) ---
        JPanel riskPanel = new JPanel();
        riskPanel.setLayout(new BoxLayout(riskPanel, BoxLayout.X_AXIS));
        JSpinner riskNum = new JSpinner();
        riskNum.setModel(new SpinnerNumberModel(10, 10, 50, 1));
        JButton riskButton = new JButton("*** View Top Risk Hackers ***");
        riskButton.addActionListener(e -> {
            JFrame display = new JFrame("[CLASSIFIED] Top Risk Hackers");

            display.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            display.setSize(400, 500);
            display.setLayout(new BorderLayout());

            JPanel mainPanel = new JPanel();
            mainPanel.setLayout(new BorderLayout());
            mainPanel.setBackground(Color.BLACK);
            mainPanel.setBorder(new LineBorder(Color.RED, 3, true));

            int val = (int) riskNum.getValue();
            JLabel title = new JLabel(String.format("TOP %d RISK SCORE", val), SwingConstants.CENTER);
            title.setForeground(Color.RED);
            title.setFont(new Font("Monospaced", Font.BOLD, 24));
            mainPanel.add(title, BorderLayout.NORTH);

            StringBuilder sb = new StringBuilder();
            int index = 1;
            ArrayList<Hacker> arr = cyberCrimeInvestigation.getTopRiskHackers(val);
            for (Hacker h : arr) {
                sb.append("Number " + index++ + " (Risk Score: " + String.format("%.1f", cyberCrimeInvestigation.getRiskScore(h)) + "): ");
                sb.append(h.toString() + "\n\n");
            }

            JTextArea incidentArea = new JTextArea();
            incidentArea.setEditable(false);
            incidentArea.setBackground(Color.BLACK);
            incidentArea.setForeground(Color.GREEN);
            incidentArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            incidentArea.setLineWrap(true);
            incidentArea.setWrapStyleWord(true);
            incidentArea.setText(sb.toString());

            JScrollPane scrollPane = new JScrollPane(incidentArea);
            scrollPane.setPreferredSize(new Dimension(580, 375));
            mainPanel.add(scrollPane, BorderLayout.CENTER);

            display.add(mainPanel);
            display.setVisible(true);
        });

        riskPanel.add(riskNum);
        riskPanel.add(riskButton);

        // --- Analytics panel (country hotspots + incidents-by-year trend) ---
        JPanel analyticsPanel = new JPanel();
        analyticsPanel.setLayout(new BoxLayout(analyticsPanel, BoxLayout.X_AXIS));
        JButton analyticsButton = new JButton("*** View Analytics (Hotspots & Trends) ***");
        analyticsButton.addActionListener(e -> {
            JFrame display = new JFrame("[CLASSIFIED] Threat Analytics");

            display.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            display.setSize(400, 500);
            display.setLayout(new BorderLayout());

            JPanel mainPanel = new JPanel();
            mainPanel.setLayout(new BorderLayout());
            mainPanel.setBackground(Color.BLACK);
            mainPanel.setBorder(new LineBorder(Color.RED, 3, true));

            JLabel title = new JLabel("THREAT ANALYTICS", SwingConstants.CENTER);
            title.setForeground(Color.RED);
            title.setFont(new Font("Monospaced", Font.BOLD, 24));
            mainPanel.add(title, BorderLayout.NORTH);

            StringBuilder sb = new StringBuilder();
            sb.append("=== Incidents by Country (Hotspots) ===\n\n");
            Map<String, Integer> hotspots = cyberCrimeInvestigation.getCountryHotspots();
            for (Map.Entry<String, Integer> entry : hotspots.entrySet()) {
                sb.append(entry.getKey() + ": " + entry.getValue() + " incident(s)\n");
            }

            sb.append("\n=== Incidents by Year (Trend) ===\n\n");
            Map<String, Integer> trend = cyberCrimeInvestigation.getIncidentTrendByYear();
            for (Map.Entry<String, Integer> entry : trend.entrySet()) {
                sb.append(entry.getKey() + ": " + entry.getValue() + " incident(s)\n");
            }

            JTextArea incidentArea = new JTextArea();
            incidentArea.setEditable(false);
            incidentArea.setBackground(Color.BLACK);
            incidentArea.setForeground(Color.GREEN);
            incidentArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            incidentArea.setLineWrap(true);
            incidentArea.setWrapStyleWord(true);
            incidentArea.setText(sb.toString());

            JScrollPane scrollPane = new JScrollPane(incidentArea);
            scrollPane.setPreferredSize(new Dimension(580, 375));
            mainPanel.add(scrollPane, BorderLayout.CENTER);

            display.add(mainPanel);
            display.setVisible(true);
        });

        analyticsPanel.add(analyticsButton);

        inputPanel.add(mergePanel);
        inputPanel.add(osPanel);
        inputPanel.add(mostWantedPanel);
        inputPanel.add(riskPanel);
        inputPanel.add(analyticsPanel);
        return inputPanel;
    }

    private static boolean contains(LLNode<Hacker>[] ht, String name) {
        LLNode<Hacker> node = ht[Math.abs(name.hashCode())%ht.length];
        while (node != null) {
            if (node.getData() != null && node.getData().getName().equals(name)) { 
                return true;
            }
            node = node.getNext();
        } 
        return false;
    }

    private ArrayList<String> getOSs(LLNode<Hacker>[] ht) {
        ArrayList<String> os = new ArrayList<>();
        for (LLNode<Hacker> h : ht) {
            while (h != null) {
                if (h.getData() != null) {
                    for (Incident i : h.getData().getIncidents()) {
                        if (!os.contains(i.getOS())) {
                            os.add(i.getOS());
                        }
                    }
                }
                h = h.getNext();
            }
        }
        Collections.sort(os);
        return os;
    }

    private JPanel createInputPanel() { 
        JPanel inputPanel = new JPanel();
        inputPanel.setBackground(Color.BLACK);
 
        JComboBox<String> comboBox = new JComboBox<>(new String[]{"hackerTest.in", "hacker1.in", "hacker2.in", "hacker3.in", "hacker4.in"}); 
        comboBox.setSelectedIndex(0);

        JButton button = new JButton("Read Input File"); 
        button.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                runStudentCode(() -> {
                    cyberCrimeInvestigation.initializeDatabase(path + (String)comboBox.getSelectedItem());
                    hackerPanel.removeAll();   
                    comboBox.removeItemAt(comboBox.getSelectedIndex());
                    int i = 0;
                    for (LLNode<Hacker> node : cyberCrimeInvestigation.getHackerDatabase()) {
                        ((HackerDatabase)hackerPanel).addIndex(i++);
                        while (node != null) {
                            Hacker hacker = node.getData();
                            ((HackerDatabase)hackerPanel).addHacker(hacker);
                            hacker1.addItem(hacker.getName());
                            hacker2.addItem(hacker.getName());
                            node = node.getNext();
                        }
                    }  
                    refreshDriver(); 
                });
            }
        });
  
        inputPanel.add(button);
        inputPanel.add(comboBox);
        return inputPanel;
    }
 

    private void runStudentCode(Runnable task) {
        this.runStudentCode(Executors.callable(task));
    }

    private <T> void runStudentCode(Callable<T> task) {  
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                try {
                    task.call();
                } catch (Exception e) {
                    SwingUtilities.invokeLater(() ->  e.printStackTrace());
                }
                this.done();
                actionTimer = null;
                return null;
            } 
        }; 
        actionTimer = new Timer(TIMEOUT, e -> {
            if (!worker.isDone()) {
                worker.cancel(true);
                actionTimer = null;
                int choice = JOptionPane.showConfirmDialog( null, 
                    "Solution code is taking more time than expected -- if you're not using the debugger right now, there may be an infinite loop.\nWould you like to close the Driver?", 
                    "Warning", 
                    JOptionPane.YES_NO_OPTION, 
                    JOptionPane.WARNING_MESSAGE
                );
                if (choice == JOptionPane.YES_OPTION) {
                    display.dispose(); 
                    System.exit(0);
                }
            }
        });
        actionTimer.start();
        worker.execute(); 
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Driver());
    }


    private class HackerDatabase extends JPanel {
        private JScrollPane scrollPanel;
        private JPanel hackersPanel;
    
        public HackerDatabase() {
            super();
            this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            this.setBackground(Color.GRAY);
            
            scrollPanel = new JScrollPane();
            hackersPanel = new JPanel();
            hackersPanel.setLayout(new BoxLayout(hackersPanel, BoxLayout.Y_AXIS));
            hackersPanel.setBackground(Color.BLACK);
            scrollPanel.setViewportView(hackersPanel);
            scrollPanel.setBorder(new LineBorder(Color.RED, 3, true));
            
            this.add(scrollPanel);
        } 

        @Override
        public void removeAll() {
            hackersPanel.removeAll();
        }
    
        public void addHacker(Hacker h) {
            for (Component component : hackersPanel.getComponents()) {
                if (component instanceof HackerPanel) {
                    HackerPanel panel = (HackerPanel) component;
                    if (panel.hacker != null && panel.hacker.equals(h)) {
                        panel.updatePanel();
                        return;
                    }
                }
            }
            
            HackerPanel hackerPanel = new HackerPanel(h);
            hackersPanel.add(hackerPanel);
        }

        public void addIndex(int i) {
            for (Component component : hackersPanel.getComponents()) {
                if (component instanceof HackerPanel) {
                    HackerPanel panel = (HackerPanel) component;
                    if (panel.hacker == null) {
                        continue;
                    }
                }
            }
            
            HackerPanel hackerPanel = new HackerPanel(i);
            hackersPanel.add(hackerPanel);
        }
        
        public void updatePanel() {
            for (Component component : hackersPanel.getComponents()) {
                if (component instanceof HackerPanel) {
                    HackerPanel panel = (HackerPanel) component;
                    if (panel.hacker != null && !Driver.contains(cyberCrimeInvestigation.getHackerDatabase(), panel.hacker.getName())) {    
                        hackersPanel.remove(component);  
                    } else {
                        panel.updatePanel();
                    }
                }
            }
            this.revalidate();
            this.repaint();
        }
    }
    
    private class HackerPanel extends JPanel {
        private Hacker hacker;
        private JLabel hackerInfo;
        private JButton incidentButton;
        private JButton deleteButton;

        private ArrayList<IncidentPanel> incidentPanels = new ArrayList<>();
    
        public HackerPanel(Hacker hacker) {
            super();
            this.hacker = hacker;
            this.setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
            this.setBackground(Color.BLACK);
            this.setBorder(new LineBorder(Color.RED, 2, true));
            
            hackerInfo = new JLabel(hackerTitle());
            hackerInfo.setForeground(Color.GREEN);
            hackerInfo.setFont(new Font("Monospaced", Font.PLAIN, 12));
            
            incidentButton = new JButton("View Incidents");
            incidentButton.setBackground(Color.BLACK);
            incidentButton.setForeground(Color.GREEN);
            incidentButton.setFont(new Font("Monospaced", Font.BOLD, 12));
            incidentButton.setBorder(new LineBorder(Color.RED, 2, true));
            incidentButton.addActionListener(e -> {
                incidentPanels.add(new IncidentPanel(hacker));
            });

            deleteButton = new JButton("Delete File");
            deleteButton.setBackground(Color.BLACK);
            deleteButton.setForeground(Color.GREEN);
            deleteButton.setFont(new Font("Monospaced", Font.BOLD, 12));
            deleteButton.setBorder(new LineBorder(Color.RED, 2, true)); 
            deleteButton.addActionListener(e -> {
                cyberCrimeInvestigation.delete(hacker.getName());
                refreshDriver();
            });
            
            this.add(hackerInfo);
            this.add(incidentButton);
            this.add(deleteButton);
        }

        public HackerPanel(int index) {
            super();
            this.hacker = null;
            this.setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
            this.setBackground(Color.DARK_GRAY);
            this.setBorder(new LineBorder(Color.RED, 2, true));
            
            hackerInfo = new JLabel("<html><br/>Index " + index + "<br/></html>");
            hackerInfo.setForeground(Color.GREEN);
            hackerInfo.setFont(new Font("Monospaced", Font.PLAIN, 12));
        
            this.add(hackerInfo);
        }
    
        private String hackerTitle() {
            return "<html><br/>Name: " + hacker.getName() + "</html>";
        }
        
        public void updatePanel() {
            if (this.hacker == null) return; // don't update panel if it represents index
            hackerInfo.setText(hackerTitle());
            for (IncidentPanel panel : incidentPanels) {
                if (panel != null && panel.isVisible()) {
                    panel.updatePanel();
                } else {
                    incidentPanels.remove(panel);
                }
            } 
        }
    }
    

    private class IncidentPanel extends JFrame {
        private Hacker hacker;
        private JTextArea hackerInfo = new JTextArea();
        private JTextArea incidentArea = new JTextArea();

        public void updatePanel() {
            hackerInfo.setText("Suspect: " + hacker.getName() + "\n" +
            "Aliases: " + hacker.getAliases().toString() + "\n" +
            "Incidents: " + hacker.numIncidents());


            ArrayList<Incident> incidents = hacker.getIncidents();
            incidentArea.setText("");
            for (Incident inc : incidents) {
                incidentArea.append("- Date: " + inc.getDate() + "\n" +
                                    "  OS: " + inc.getOS() + "\n" +
                                    "  Web Server: " + inc.getWebServer() + "\n" +
                                    "  URL Hash: " + inc.getURLHash() + "\n\n");
            }

            this.revalidate();
            this.repaint();
        }
    
        public IncidentPanel(Hacker h) {
            super("[CLASSIFIED] Incident Report");
            this.hacker = h;
            
            this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            this.setSize(400, 500);
            this.setLayout(new BorderLayout());
             
            JPanel mainPanel = new JPanel();
            mainPanel.setLayout(new BorderLayout());
            mainPanel.setBackground(Color.BLACK);
            mainPanel.setBorder(new LineBorder(Color.RED, 3, true));
             
            JLabel title = new JLabel("TOP SECRET", SwingConstants.CENTER);
            title.setForeground(Color.RED);
            title.setFont(new Font("Monospaced", Font.BOLD, 24));
            mainPanel.add(title, BorderLayout.NORTH);
              
            hackerInfo.setEditable(false);
            hackerInfo.setBackground(Color.BLACK);
            hackerInfo.setForeground(Color.GREEN);
            hackerInfo.setFont(new Font("Monospaced", Font.PLAIN, 14));
            hackerInfo.setBorder(new EmptyBorder(10, 10, 10, 10));
            mainPanel.add(hackerInfo, BorderLayout.CENTER);
             
            incidentArea.setEditable(false);
            incidentArea.setBackground(Color.BLACK);
            incidentArea.setForeground(Color.GREEN);
            incidentArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
            incidentArea.setLineWrap(true);
            incidentArea.setWrapStyleWord(true);
             
            
            JScrollPane scrollPane = new JScrollPane(incidentArea);
            scrollPane.setPreferredSize(new Dimension(580, 325));
            mainPanel.add(scrollPane, BorderLayout.SOUTH);
            
            updatePanel();

            this.add(mainPanel);
            this.setVisible(true);
        }
    }
    
}