/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.oopgame;

import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

/**
 *
 * @author USER
 */
public class MainFrameGame extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(MainFrameGame.class.getName());

    /**
     * Creates new form MainFrameGame
     */
    private String settingPlayer;
    private String guessingPlayer;
    private String revealingPlayer;
    private boolean settingUpPhase = true;
    private JButton[] cardButtons = new JButton[20];
    private Map<JButton, String> cardValues = new HashMap<>();
    private String player1Name;
    private String player2Name;
    private int player1Score = 0;
    private int player2Score = 0;
    private int guessingPlayerScore = 0;
    private int revealingPlayerScore = 0;
    private boolean player1IsGuessing = true;

    private JButton firstFlipped = null;
    private JButton secondFlipped = null;
    private Timer guessingTimer;        // Swing Timer
    private int timeLeft = 60;          // 60-second countdown
    private Timer revealingTimer;
    private int revealingTimeLeft = 30;


    private JButton firstReveal = null;
    private JButton secondReveal = null;
    private boolean revealingMode = false;



    private int roundsCompleted = 0;


    public MainFrameGame() {
        initComponents();

        // Use the panels created by the GUI builder; do not reassign them here.
        HomePnl.setVisible(true);
        playSetupPnl.setVisible(false);
        homePageTextSetup();

        initCardSetupPanel();
        
    }
    private void initCardSetupPanel() {

        // ensure the panel is empty and use a simple grid layout so
        // buttons added programmatically are arranged and visible
        cardSetupPanel.removeAll();
        cardSetupPanel.setLayout(new java.awt.GridLayout(5, 4, 65, 25));
        cardSetupPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 15, 20));

        cardSetupPanel.setBackground(Color.WHITE);

        for (int i = 0; i < cardButtons.length; i++) {
            JButton btn = new JButton("");
            btn.setFont(new Font("Verdana", Font.BOLD, 16));
            btn.setPreferredSize(new Dimension(100, 40));
            btn.setFocusPainted(false);
            btn.setHorizontalAlignment(SwingConstants.CENTER);
            btn.setVerticalAlignment(SwingConstants.CENTER);
            btn.setBackground(new Color(255, 204, 204));
            btn.setOpaque(false);
            btn.setBorderPainted(true);

            btn.addActionListener(e -> cardButtonClicked(btn));
            cardButtons[i] = btn;
            cardSetupPanel.add(btn);
        }

        // refresh the panel
        cardSetupPanel.revalidate();
        cardSetupPanel.repaint();
    }

    private void cardButtonClicked(JButton btn) {
        // TODO Auto-generated method stub
        if (settingUpPhase) {
            String value = JOptionPane.showInputDialog(this, "Enter card value:");
            if (value != null && !value.trim().isEmpty()) {
                cardValues.put(btn, value.trim());
                btn.setText(value.trim()); // temporarily show so Player 1 knows
                btn.setFont(new Font("Verdana", Font.BOLD, 16));
                btn.setBackground(new Color(204, 255, 204));
            }
            else {
                cardValues.remove(btn);
                btn.setText("");
                btn.setBackground(new Color(255, 204, 204)); // 🔴 revert to light red
            }
        } 
        else if(!revealingMode)
        {
            // guessing phase
            if (cardValues.containsKey(btn)) {
                btn.setText(cardValues.get(btn)); // reveal
                btn.setEnabled(false); // disable once revealed

                if(firstFlipped == null)
                {
                    firstFlipped = btn;
                }
                else
                {
                    secondFlipped = btn;
                    
                    // Disable all buttons temporarily
                    for (JButton b : cardButtons) b.setEnabled(false);

                    // Check match after short delay (so player can see second card)
                    Timer timer = new Timer(800, e -> {
                        if (cardValues.get(firstFlipped).equals(cardValues.get(secondFlipped))) {
                            // Match: keep revealed
                            firstFlipped.setEnabled(false);   // optional: prevent clicking again
                            secondFlipped.setEnabled(false);
                            firstFlipped.setBackground(new Color(204, 255, 204));
                            secondFlipped.setBackground(new Color(204, 255, 204));

                            guessingPlayerScore += 10;
                            if(guessingPlayer.equalsIgnoreCase(player1Name))
                            {
                                player1Score = guessingPlayerScore;
                                player1ScoreLbl.setHorizontalAlignment(SwingConstants.CENTER);
                                player1ScoreLbl.setText(String.valueOf(guessingPlayerScore));
                            }
                            else
                            {
                                player2Score = guessingPlayerScore;
                                player2ScoreLbl.setText(String.valueOf(guessingPlayerScore));
                                player2ScoreLbl.setHorizontalAlignment(SwingConstants.CENTER);
                            }
                            // check if player already matched all cards
                            int maxScore = 100; // 10 points per match
                            if (guessingPlayerScore >= maxScore) {
                                // stop timer
                                if (guessingTimer != null && guessingTimer.isRunning()) {
                                    guessingTimer.stop();
                                }

                                // show message
                                JOptionPane.showMessageDialog(this,
                                    player1Name + " matched all cards! Round complete.",
                                    "Round Complete", JOptionPane.INFORMATION_MESSAGE);

                                // optionally end the round immediately
                                endRevealingRound();
                                return; // exit timer action
                            }
                        } else {
                            // Not a match: hide numbers again
                            firstFlipped.setText("");
                            secondFlipped.setText("");
                        }

                        // Reset for next turn
                        firstFlipped = null;
                        secondFlipped = null;

                        // Re-enable buttons that are still clickable
                        for (JButton b : cardButtons) {
                            if (b.getText().isEmpty()) b.setEnabled(true);
                        }
                    });

                    timer.setRepeats(false);
                    timer.start();
                }
            }
        }
        else
        {
            handleRevealingClick(btn);
        }
    }
    
    private void startGuessingPhase() {
        settingUpPhase = false; // Switch to guessing mode
        guessingBtnPnl.removeAll();
        guessingBtnPnl.setLayout(new java.awt.GridLayout(5, 4, 45, 38));
        guessingBtnPnl.setBorder(BorderFactory.createEmptyBorder(10, 20, 15, 20));

        // Loop through all buttons to hide their text
        for (int i = 0; i < cardButtons.length; i++) {
            JButton btn = cardButtons[i];
            btn.setPreferredSize(new Dimension(100, 40));
            btn.setText("");  // hide value
            btn.setEnabled(true);  // make clickable again
            btn.setBackground(new Color(255, 204, 204)); // reset color
            guessingBtnPnl.add(btn);
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        HomePnl = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        gameDescriptionLbl = new javax.swing.JLabel();
        newGameBtn = new javax.swing.JButton();
        playSetupPnl = new javax.swing.JPanel();
        playerSetupPnl = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        player1TxtField = new javax.swing.JTextField();
        jPanel4 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        player2TxtField = new javax.swing.JTextField();
        jPanel5 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        backBtn = new javax.swing.JButton();
        startBtn = new javax.swing.JButton();
        settingUpPnl = new javax.swing.JPanel();
        jPanel7 = new javax.swing.JPanel();
        settingPlayerLbl = new javax.swing.JLabel();
        cardSetupPanel = new javax.swing.JPanel();
        jButton1 = new javax.swing.JButton();
        toGuessingBtn = new javax.swing.JButton();
        guessingPnl = new javax.swing.JPanel();
        jPanel8 = new javax.swing.JPanel();
        guessingPlayerLblTitle = new javax.swing.JLabel();
        guessingBtnPnl = new javax.swing.JPanel();
        jPanel6 = new javax.swing.JPanel();
        player1NameLbl = new javax.swing.JLabel();
        player1ScoreLbl = new javax.swing.JLabel();
        jPanel9 = new javax.swing.JPanel();
        player2NameLbl = new javax.swing.JLabel();
        player2ScoreLbl = new javax.swing.JLabel();
        jPanel10 = new javax.swing.JPanel();
        timeLeftLbl = new javax.swing.JLabel();
        finalPnl = new javax.swing.JPanel();
        jPanel12 = new javax.swing.JPanel();
        player1ScoreFinal = new javax.swing.JLabel();
        player1NameFinal = new javax.swing.JLabel();
        playerWinnerName = new javax.swing.JLabel();
        jPanel13 = new javax.swing.JPanel();
        player1ScoreFinal1 = new javax.swing.JLabel();
        player1NameFinal1 = new javax.swing.JLabel();
        newGameBtnFinal = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        getContentPane().setLayout(new java.awt.CardLayout());

        HomePnl.setBackground(new java.awt.Color(5, 10, 36));

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));

        jLabel1.setFont(new java.awt.Font("Verdana", 1, 36)); // NOI18N
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("Memory Card Guessing Game");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, 634, Short.MAX_VALUE)
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, 92, Short.MAX_VALUE)
                .addContainerGap())
        );

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));

        jLabel2.setFont(new java.awt.Font("Verdana", 1, 24)); // NOI18N
        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setText("PvP Memory Card Guessing Game");

        gameDescriptionLbl.setText("jLabel3");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, 693, Short.MAX_VALUE)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(gameDescriptionLbl, javax.swing.GroupLayout.PREFERRED_SIZE, 645, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(gameDescriptionLbl, javax.swing.GroupLayout.PREFERRED_SIZE, 231, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
        );

        newGameBtn.setFont(new java.awt.Font("Verdana", 0, 12)); // NOI18N
        newGameBtn.setText("New Game");
        newGameBtn.addActionListener(this::newGameBtnActionPerformed);

        javax.swing.GroupLayout HomePnlLayout = new javax.swing.GroupLayout(HomePnl);
        HomePnl.setLayout(HomePnlLayout);
        HomePnlLayout.setHorizontalGroup(
            HomePnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(HomePnlLayout.createSequentialGroup()
                .addGroup(HomePnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(HomePnlLayout.createSequentialGroup()
                        .addGap(91, 91, 91)
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(HomePnlLayout.createSequentialGroup()
                        .addGap(58, 58, 58)
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(HomePnlLayout.createSequentialGroup()
                        .addGap(350, 350, 350)
                        .addComponent(newGameBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 152, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(75, Short.MAX_VALUE))
        );
        HomePnlLayout.setVerticalGroup(
            HomePnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(HomePnlLayout.createSequentialGroup()
                .addGap(32, 32, 32)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(32, 32, 32)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(newGameBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
        );

        getContentPane().add(HomePnl, "card2");

        playerSetupPnl.setBackground(new java.awt.Color(5, 10, 36));

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(5, 10, 36));
        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setText("Player 1 Name");

        player1TxtField.setFont(new java.awt.Font("Verdana", 0, 12)); // NOI18N

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(player1TxtField, javax.swing.GroupLayout.PREFERRED_SIZE, 234, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(31, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(32, 32, 32)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(29, 29, 29)
                .addComponent(player1TxtField, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel4.setBackground(new java.awt.Color(255, 255, 255));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(5, 10, 36));
        jLabel4.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel4.setText("Player 2 Name");

        player2TxtField.setFont(new java.awt.Font("Verdana", 0, 12)); // NOI18N

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, 269, Short.MAX_VALUE)
                .addContainerGap())
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(player2TxtField, javax.swing.GroupLayout.PREFERRED_SIZE, 234, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(22, 22, 22))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(32, 32, 32)
                .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 25, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(28, 28, 28)
                .addComponent(player2TxtField, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(68, Short.MAX_VALUE))
        );

        jPanel5.setBackground(new java.awt.Color(255, 255, 255));

        jLabel5.setBackground(new java.awt.Color(5, 10, 36));
        jLabel5.setFont(new java.awt.Font("Verdana", 1, 24)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(5, 10, 36));
        jLabel5.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel5.setText("Player Setup");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addContainerGap(17, Short.MAX_VALUE)
                .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 397, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(36, 36, 36))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, 59, Short.MAX_VALUE)
                .addContainerGap())
        );

        backBtn.setFont(new java.awt.Font("Verdana", 0, 12)); // NOI18N
        backBtn.setText("<- Back");
        backBtn.addActionListener(this::backBtnActionPerformed);

        startBtn.setFont(new java.awt.Font("Verdana", 0, 12)); // NOI18N
        startBtn.setText("Start");
        startBtn.addActionListener(this::startBtnActionPerformed);

        javax.swing.GroupLayout playerSetupPnlLayout = new javax.swing.GroupLayout(playerSetupPnl);
        playerSetupPnl.setLayout(playerSetupPnlLayout);
        playerSetupPnlLayout.setHorizontalGroup(
            playerSetupPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(playerSetupPnlLayout.createSequentialGroup()
                .addContainerGap(100, Short.MAX_VALUE)
                .addGroup(playerSetupPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, playerSetupPnlLayout.createSequentialGroup()
                        .addComponent(startBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(48, 48, 48))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, playerSetupPnlLayout.createSequentialGroup()
                        .addGroup(playerSetupPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(playerSetupPnlLayout.createSequentialGroup()
                                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(57, 57, 57)
                                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, playerSetupPnlLayout.createSequentialGroup()
                                .addGap(107, 107, 107)
                                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(74, 74, 74)))
                        .addGap(95, 95, 95))))
            .addGroup(playerSetupPnlLayout.createSequentialGroup()
                .addGap(37, 37, 37)
                .addComponent(backBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        playerSetupPnlLayout.setVerticalGroup(
            playerSetupPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(playerSetupPnlLayout.createSequentialGroup()
                .addGap(33, 33, 33)
                .addComponent(backBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(48, 48, 48)
                .addGroup(playerSetupPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(startBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(71, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout playSetupPnlLayout = new javax.swing.GroupLayout(playSetupPnl);
        playSetupPnl.setLayout(playSetupPnlLayout);
        playSetupPnlLayout.setHorizontalGroup(
            playSetupPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(playerSetupPnl, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        playSetupPnlLayout.setVerticalGroup(
            playSetupPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(playerSetupPnl, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        getContentPane().add(playSetupPnl, "card3");

        settingUpPnl.setBackground(new java.awt.Color(5, 10, 36));

        jPanel7.setBackground(new java.awt.Color(255, 255, 255));

        settingPlayerLbl.setFont(new java.awt.Font("Verdana", 1, 20)); // NOI18N
        settingPlayerLbl.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        settingPlayerLbl.setText("jLabel6");

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(settingPlayerLbl, javax.swing.GroupLayout.DEFAULT_SIZE, 467, Short.MAX_VALUE)
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(settingPlayerLbl, javax.swing.GroupLayout.DEFAULT_SIZE, 55, Short.MAX_VALUE)
                .addContainerGap())
        );

        cardSetupPanel.setBackground(new java.awt.Color(255, 255, 255));

        javax.swing.GroupLayout cardSetupPanelLayout = new javax.swing.GroupLayout(cardSetupPanel);
        cardSetupPanel.setLayout(cardSetupPanelLayout);
        cardSetupPanelLayout.setHorizontalGroup(
            cardSetupPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 630, Short.MAX_VALUE)
        );
        cardSetupPanelLayout.setVerticalGroup(
            cardSetupPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 321, Short.MAX_VALUE)
        );

        jButton1.setFont(new java.awt.Font("Verdana", 0, 12)); // NOI18N
        jButton1.setText("<- Back");
        jButton1.addActionListener(this::jButton1ActionPerformed);

        toGuessingBtn.setFont(new java.awt.Font("Verdana", 0, 12)); // NOI18N
        toGuessingBtn.setText("Continue");
        toGuessingBtn.addActionListener(this::toGuessingBtnActionPerformed);

        javax.swing.GroupLayout settingUpPnlLayout = new javax.swing.GroupLayout(settingUpPnl);
        settingUpPnl.setLayout(settingUpPnlLayout);
        settingUpPnlLayout.setHorizontalGroup(
            settingUpPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(settingUpPnlLayout.createSequentialGroup()
                .addGroup(settingUpPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(settingUpPnlLayout.createSequentialGroup()
                        .addGap(29, 29, 29)
                        .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(58, 58, 58)
                        .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(settingUpPnlLayout.createSequentialGroup()
                        .addGap(96, 96, 96)
                        .addComponent(cardSetupPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(100, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, settingUpPnlLayout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(toGuessingBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(40, 40, 40))
        );
        settingUpPnlLayout.setVerticalGroup(
            settingUpPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(settingUpPnlLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(settingUpPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(26, 26, 26)
                .addComponent(cardSetupPanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(toGuessingBtn, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(35, Short.MAX_VALUE))
        );

        getContentPane().add(settingUpPnl, "card4");

        guessingPnl.setBackground(new java.awt.Color(5, 10, 36));

        guessingPlayerLblTitle.setFont(new java.awt.Font("Verdana", 1, 20)); // NOI18N
        guessingPlayerLblTitle.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        guessingPlayerLblTitle.setText("jLabel6");

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(guessingPlayerLblTitle, javax.swing.GroupLayout.DEFAULT_SIZE, 453, Short.MAX_VALUE)
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(guessingPlayerLblTitle, javax.swing.GroupLayout.DEFAULT_SIZE, 55, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout guessingBtnPnlLayout = new javax.swing.GroupLayout(guessingBtnPnl);
        guessingBtnPnl.setLayout(guessingBtnPnlLayout);
        guessingBtnPnlLayout.setHorizontalGroup(
            guessingBtnPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 574, Short.MAX_VALUE)
        );
        guessingBtnPnlLayout.setVerticalGroup(
            guessingBtnPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 355, Short.MAX_VALUE)
        );

        player1NameLbl.setFont(new java.awt.Font("Verdana", 1, 15)); // NOI18N
        player1NameLbl.setText("jLabel6");

        player1ScoreLbl.setFont(new java.awt.Font("Verdana", 0, 28)); // NOI18N
        player1ScoreLbl.setText("jLabel7");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(player1NameLbl, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addComponent(player1ScoreLbl, javax.swing.GroupLayout.PREFERRED_SIZE, 183, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 1, Short.MAX_VALUE))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(player1NameLbl, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(player1ScoreLbl)
                .addContainerGap(19, Short.MAX_VALUE))
        );

        player2NameLbl.setFont(new java.awt.Font("Verdana", 1, 15)); // NOI18N
        player2NameLbl.setText("jLabel6");

        player2ScoreLbl.setFont(new java.awt.Font("Verdana", 0, 28)); // NOI18N
        player2ScoreLbl.setText("jLabel7");

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(player2NameLbl, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel9Layout.createSequentialGroup()
                .addComponent(player2ScoreLbl, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(player2NameLbl, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(player2ScoreLbl)
                .addContainerGap(19, Short.MAX_VALUE))
        );

        timeLeftLbl.setFont(new java.awt.Font("Verdana", 1, 36)); // NOI18N
        timeLeftLbl.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        timeLeftLbl.setText("jLabel10");

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(timeLeftLbl, javax.swing.GroupLayout.DEFAULT_SIZE, 184, Short.MAX_VALUE)
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(timeLeftLbl, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout guessingPnlLayout = new javax.swing.GroupLayout(guessingPnl);
        guessingPnl.setLayout(guessingPnlLayout);
        guessingPnlLayout.setHorizontalGroup(
            guessingPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(guessingPnlLayout.createSequentialGroup()
                .addContainerGap(30, Short.MAX_VALUE)
                .addGroup(guessingPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, guessingPnlLayout.createSequentialGroup()
                        .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(185, 185, 185))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, guessingPnlLayout.createSequentialGroup()
                        .addComponent(guessingBtnPnl, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(guessingPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jPanel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(guessingPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(jPanel9, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jPanel6, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(26, 26, 26))))
        );
        guessingPnlLayout.setVerticalGroup(
            guessingPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(guessingPnlLayout.createSequentialGroup()
                .addGap(33, 33, 33)
                .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(guessingPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(guessingBtnPnl, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(guessingPnlLayout.createSequentialGroup()
                        .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jPanel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap(57, Short.MAX_VALUE))
        );

        getContentPane().add(guessingPnl, "card5");

        finalPnl.setBackground(new java.awt.Color(5, 10, 36));

        player1ScoreFinal.setFont(new java.awt.Font("Verdana", 1, 36)); // NOI18N
        player1ScoreFinal.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        player1ScoreFinal.setText("jLabel7");

        player1NameFinal.setFont(new java.awt.Font("Verdana", 0, 22)); // NOI18N
        player1NameFinal.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        player1NameFinal.setText("jLabel7");

        javax.swing.GroupLayout jPanel12Layout = new javax.swing.GroupLayout(jPanel12);
        jPanel12.setLayout(jPanel12Layout);
        jPanel12Layout.setHorizontalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(player1ScoreFinal, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 292, Short.MAX_VALUE)
            .addComponent(player1NameFinal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel12Layout.setVerticalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel12Layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(player1NameFinal, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(player1ScoreFinal, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        playerWinnerName.setFont(new java.awt.Font("Verdana", 1, 40)); // NOI18N
        playerWinnerName.setForeground(new java.awt.Color(255, 255, 255));
        playerWinnerName.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        playerWinnerName.setText("jLabel6");

        player1ScoreFinal1.setFont(new java.awt.Font("Verdana", 1, 33)); // NOI18N
        player1ScoreFinal1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        player1ScoreFinal1.setText("jLabel7");

        player1NameFinal1.setFont(new java.awt.Font("Verdana", 0, 22)); // NOI18N
        player1NameFinal1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        player1NameFinal1.setText("jLabel7");

        javax.swing.GroupLayout jPanel13Layout = new javax.swing.GroupLayout(jPanel13);
        jPanel13.setLayout(jPanel13Layout);
        jPanel13Layout.setHorizontalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(player1ScoreFinal1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 280, Short.MAX_VALUE)
            .addComponent(player1NameFinal1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        jPanel13Layout.setVerticalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel13Layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(player1NameFinal1, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(player1ScoreFinal1, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(38, Short.MAX_VALUE))
        );

        newGameBtnFinal.setText("New Game");

        javax.swing.GroupLayout finalPnlLayout = new javax.swing.GroupLayout(finalPnl);
        finalPnl.setLayout(finalPnlLayout);
        finalPnlLayout.setHorizontalGroup(
            finalPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(finalPnlLayout.createSequentialGroup()
                .addGroup(finalPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(finalPnlLayout.createSequentialGroup()
                        .addGap(84, 84, 84)
                        .addComponent(jPanel12, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(57, 57, 57)
                        .addComponent(jPanel13, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(finalPnlLayout.createSequentialGroup()
                        .addGap(333, 333, 333)
                        .addComponent(newGameBtnFinal, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(finalPnlLayout.createSequentialGroup()
                        .addGap(182, 182, 182)
                        .addComponent(playerWinnerName, javax.swing.GroupLayout.PREFERRED_SIZE, 454, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(113, Short.MAX_VALUE))
        );
        finalPnlLayout.setVerticalGroup(
            finalPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, finalPnlLayout.createSequentialGroup()
                .addContainerGap(37, Short.MAX_VALUE)
                .addComponent(playerWinnerName, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(finalPnlLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel13, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel12, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(31, 31, 31)
                .addComponent(newGameBtnFinal, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(75, 75, 75))
        );

        getContentPane().add(finalPnl, "card6");

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void newGameBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_newGameBtnActionPerformed
        // TODO add your handling code here:
        HomePnl.setVisible(false);
        playSetupPnl.setVisible(true);
        
    }//GEN-LAST:event_newGameBtnActionPerformed

    private void backBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_backBtnActionPerformed
        // TODO add your handling code here:
        playSetupPnl.setVisible(false);
        HomePnl.setVisible(true);
    }//GEN-LAST:event_backBtnActionPerformed

    private void startBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_startBtnActionPerformed
        // TODO add your handling code here:
        player1Name = player1TxtField.getText().trim();
        player2Name = player2TxtField.getText().trim();

        if(player1Name.isEmpty() || player2Name.isEmpty())
        {
            JOptionPane.showMessageDialog(playerSetupPnl, "Input Player Name/s");
            return;
        }

        settingPlayer = player1Name;
        guessingPlayer = player2Name;
        revealingPlayer = player1Name;

        JOptionPane.showMessageDialog(playerSetupPnl, settingPlayer + " to set up the cards", "Setting Up Phase", JOptionPane.INFORMATION_MESSAGE);
        settingUpPhase = true;

        HomePnl.setVisible(false);
        playSetupPnl.setVisible(false);
        settingUpPnl.setVisible(true);
        settingPlayerLbl.setText(settingPlayer + " to Setup Cards (Numbers 1-10)");
    }//GEN-LAST:event_startBtnActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
        playSetupPnl.setVisible(true);
        settingUpPnl.setVisible(false);
    }//GEN-LAST:event_jButton1ActionPerformed

    private void toGuessingBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_toGuessingBtnActionPerformed
        // TODO add your handling code here:
        boolean allSet = true;

        for (JButton btn : cardButtons) {
            // Check if this button has a stored value
            if (!cardValues.containsKey(btn)) {
                allSet = false;
                break;
            }
        }

        if (!allSet) {
            JOptionPane.showMessageDialog(this,
                "Please assign all card values before continuing.",
                "Incomplete Setup",
                JOptionPane.WARNING_MESSAGE);
            return; // stop here
        }
        
        HashSet<String> uniqueValues = new HashSet<String>();
        for (int i = 0; i < cardButtons.length; i++) {
            JButton btn = cardButtons[i];
            String value = cardValues.get(btn);
            if (uniqueValues.contains(value)) {
                continue; // already seen this value
            } else {
                uniqueValues.add(value);
            }
        }

        // ✅ Optional: Check that each number appears exactly twice
        HashMap<String, Integer> countMap = new HashMap<String, Integer>();
        for (int i = 0; i < cardButtons.length; i++) {
            JButton btn = cardButtons[i];
            String value = cardValues.get(btn);

            if (countMap.containsKey(value)) {
                countMap.put(value, countMap.get(value) + 1);
            } else {
                countMap.put(value, 1);
            }
        }

        boolean validPairs = true;
        for (String key : countMap.keySet()) {
            if (countMap.get(key) != 2) {
                validPairs = false;
                break;
            }
        }
        if (!validPairs) {
            JOptionPane.showMessageDialog(this, 
                "Each number must appear exactly twice (e.g., two 1’s, two 2’s, etc.).", 
                "Invalid Setup", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this, "<html>" + 
            guessingPlayer + " to guess the pairs of cards! (Pairs of 1-10) <br>60-second Timer will start after you click OK" + "</html>", 
            "ROUND 1 - Guessing", JOptionPane.INFORMATION_MESSAGE);



        // ✅ All cards have values — proceed to next phase
        settingUpPnl.setVisible(false);
        guessingPnl.setVisible(true);
        guessingPlayerLblTitle.setText(guessingPlayer + " To Match the Cards (Numbers 1- 10)");
        player1NameLbl.setText(player1Name);
        player2NameLbl.setText(player2Name);

        player1ScoreLbl.setText(String.valueOf(player1Score));
        player1ScoreLbl.setHorizontalAlignment(SwingConstants.CENTER);
        player2ScoreLbl.setText(String.valueOf(player2Score));
        player2ScoreLbl.setHorizontalAlignment(SwingConstants.CENTER);

        // set timer label and start countdown
        timeLeft = 60; // reset to 60 seconds
        timeLeftLbl.setText(String.valueOf(timeLeft));

        if (guessingTimer != null && guessingTimer.isRunning()) {
            guessingTimer.stop();
        }

        guessingTimer = new Timer(1000, e -> {
            timeLeft--;
            timeLeftLbl.setText(String.valueOf(timeLeft));

            if (timeLeft <= 0) {
                guessingTimer.stop();

                if (allPairsFound()) {
                    // Player 2 already found all pairs — skip reveal phase
                    if(guessingPlayer.equals(player2Name))
                    {
                        JOptionPane.showMessageDialog(this, player2Name + " found all pairs!");
                    }
                    else
                    {
                        JOptionPane.showMessageDialog(this, player1Name + " found all pairs!");
                    }
                    endRevealingRound();
                } else {
                    // Proceed to reveal phase
                    revealingMode = true;
                    // determine who will reveal (the other player)
                    revealingPlayer = guessingPlayer.equals(player2Name) ? player1Name : player2Name;
                    guessingPlayerLblTitle.setText(revealingPlayer + " Reveals Answers (Numbers 1-10)");
                    JOptionPane.showMessageDialog(this, revealingPlayer + " will now reveal the remaining pairs!", "Revealing Phase", JOptionPane.INFORMATION_MESSAGE);
                    startRevealingTimer();
                    
                    
                    // Reset hidden buttons for reveal phase
                    for (JButton b : cardButtons) {
                        if (!b.getBackground().equals(new Color(204, 255, 204))) { // keep matched visible
                            b.setText("");
                            b.setEnabled(true);
                        }
                    }
                    endGuessingRound();
                    return;
                }
            }
        });

        guessingTimer.start();


        startGuessingPhase();
        revalidate();
        repaint();
    }//GEN-LAST:event_toGuessingBtnActionPerformed

    private boolean allPairsFound() {
        // TODO Auto-generated method stub
        for (JButton btn : cardButtons) {
            // if any button is still empty or not matched
            if (btn.getText().isEmpty() || btn.getBackground().equals(new Color(255, 204, 204))) {
                return false;
            }
        }
        return true;
    }
    private void endGuessingRound() {
        // TODO Auto-generated method stub
        // stop timer
        if (guessingTimer != null) {
            guessingTimer.stop();
        }

        // enable buttons for revealing phase
        for (JButton btn : cardButtons) {
            btn.setEnabled(true);  // enable all for revealing
            // optionally reset their text if you want to hide them again
            // btn.setText("");  
        }

        revealingMode = true; // now clicks go to revealing logic
        // set revealing player label
        revealingPlayer = guessingPlayer.equals(player2Name) ? player1Name : player2Name;
        guessingPlayerLblTitle.setText(revealingPlayer + " Reveals Answers (Numbers 1-10)");
    }

    private void handleRevealingClick(JButton btn) {
        if (btn.getText().isEmpty()) {
            btn.setText(cardValues.get(btn));
            btn.setEnabled(false);

            if (firstReveal == null) {
                firstReveal = btn;
            } else {
                secondReveal = btn;

                // disable remaining hidden buttons temporarily
                for (JButton b : cardButtons) {
                    if (b.getText().isEmpty()) b.setEnabled(false);
                }

                // short delay to show second card
                Timer timer = new Timer(800, e -> {
                    String val1 = cardValues.get(firstReveal);
                    String val2 = cardValues.get(secondReveal);

                    if (val1.equals(val2)) {
                        // revealing player gets points
                        if(guessingPlayer.equals(player2Name))
                        {
                            player1ScoreLbl.setText(String.valueOf(player1Score += 10));
                        }
                        else
                        {
                            player2ScoreLbl.setText(String.valueOf(player2Score += 10));
                        }

                        firstReveal.setBackground(new Color(204, 255, 204));
                        secondReveal.setBackground(new Color(204, 255, 204));
                    } else {
                        // guessing player gets points
                        guessingPlayerScore += 10;
                        if(guessingPlayer.equals(player2Name))
                        {
                            player2ScoreLbl.setText(String.valueOf(guessingPlayerScore));
                        }
                        else
                        {
                            player1ScoreLbl.setText(String.valueOf(guessingPlayerScore));
                        }

                        firstReveal.setText("");
                        secondReveal.setText("");

                        firstReveal.setBackground(new Color(255, 204, 204));
                        secondReveal.setBackground(new Color(255, 204, 204));
                    }

                    // reset for next pair
                    firstReveal = null;
                    secondReveal = null;

                    // enable remaining hidden buttons
                    for (JButton b : cardButtons) {
                        if (b.getText().isEmpty()) b.setEnabled(true);
                    }

                });
                timer.setRepeats(false);
                timer.start();
            }
        }
    }
    private void endRevealingRound() {
        revealingMode = false;

        // stop timers if running
        if (revealingTimer != null && revealingTimer.isRunning()) revealingTimer.stop();
        if (guessingTimer != null && guessingTimer.isRunning()) guessingTimer.stop();

        // mark a completed round
        roundsCompleted++;

        if (roundsCompleted >= 2) {
            // both rounds finished — determine winner and show final panel
            determineAndShowWinner();
            return;
        }

        // swap roles for next round
        String temp = guessingPlayer;
        guessingPlayer = settingPlayer;
        settingPlayer = temp;

        // Prepare for next round setup
        resetBoardForNextRound();
    }

    private void determineAndShowWinner() {
        // ensure timers are stopped
        if (guessingTimer != null && guessingTimer.isRunning()) guessingTimer.stop();
        if (revealingTimer != null && revealingTimer.isRunning()) revealingTimer.stop();

        String winnerText;
        if (player1Score > player2Score) {
            winnerText = player1Name + " wins!";
        } else if (player2Score > player1Score) {
            winnerText = player2Name + " wins!";
        } else {
            winnerText = "It's a tie!";
        }

        playerWinnerName.setText(winnerText);
        player1NameFinal.setText(player1Name == null ? "" : player1Name);
        player1ScoreFinal.setText(String.valueOf(player1Score));
        player1NameFinal1.setText(player2Name == null ? "" : player2Name);
        player1ScoreFinal1.setText(String.valueOf(player2Score));

        // show final panel
        settingUpPnl.setVisible(false);
        guessingPnl.setVisible(false);
        finalPnl.setVisible(true);
        revalidate();
        repaint();
    }

    private void resetAllGameData() {
        // reset scores and rounds
        player1Score = 0;
        player2Score = 0;
        guessingPlayerScore = 0;
        revealingPlayerScore = 0;
        roundsCompleted = 0;

        // reset names
        player1Name = "";
        player2Name = "";
        settingPlayer = null;
        guessingPlayer = null;

        // reset UI fields
        player1TxtField.setText("");
        player2TxtField.setText("");
        player1NameLbl.setText("");
        player2NameLbl.setText("");
        player1ScoreLbl.setText("0");
        player2ScoreLbl.setText("0");

        // clear card values and reset buttons
        cardValues.clear();
        for (JButton b : cardButtons) {
            if (b != null) {
                b.setText("");
                b.setEnabled(true);
                b.setBackground(new Color(255, 204, 204));
            }
        }

        // ensure timers stopped
        if (guessingTimer != null && guessingTimer.isRunning()) guessingTimer.stop();
        if (revealingTimer != null && revealingTimer.isRunning()) revealingTimer.stop();

        // reset state references and flags
        firstFlipped = null;
        secondFlipped = null;
        firstReveal = null;
        secondReveal = null;
        
        player1IsGuessing = true;
        settingUpPhase = true;
        revealingMode = false;
    }

    private void newGameBtnFinalActionPerformed(java.awt.event.ActionEvent evt) {
        resetAllGameData();
        finalPnl.setVisible(false);
        HomePnl.setVisible(true);
        initCardSetupPanel();
    }

    private void resetBoardForNextRound() {
        // TODO Auto-generated method stub
        for (JButton btn : cardButtons) {
            btn.setText("");
            btn.setEnabled(true);
            btn.setBackground(new Color(255, 204, 204)); // default color
        }

        cardValues.clear();
        
        settingUpPhase = true;       // next player sets up new cards
        firstFlipped = null;
        secondFlipped = null;
        firstReveal = null;
        secondReveal = null;
        guessingPlayerScore = 0;

        JOptionPane.showMessageDialog(this,
            (player1IsGuessing ? player2Name : player1Name) + " will now set up the cards.",
            "Setup Phase", JOptionPane.INFORMATION_MESSAGE);
        
        settingUpPnl.setVisible(true);
        settingPlayerLbl.setText(settingPlayer + " to Setup Cards (Numbers 1-10)");
        initCardSetupPanel();
        guessingPnl.setVisible(false);
    }
    private void startRevealingTimer() {
        revealingTimeLeft = 30; // reset to 30 seconds
        timeLeftLbl.setText(String.valueOf(revealingTimeLeft)); // reuse same label

        if (revealingTimer != null && revealingTimer.isRunning()) {
            revealingTimer.stop();
        }

        revealingTimer = new Timer(1000, e -> {
            revealingTimeLeft--;
            timeLeftLbl.setText(String.valueOf(revealingTimeLeft));

            boolean allRevealed = true;
            for (JButton b : cardButtons) {
                if (b.getText().isEmpty()) {
                    allRevealed = false;
                    break;
                }
            }
            if (allRevealed) {
                JOptionPane.showMessageDialog(this, "All cards revealed. Round over!");
                revealingMode = false; // end revealing phase
                endRevealingRound();
                revealingTimer.stop();
                return;
            }
            else
            {
                if (revealingTimeLeft <= 0) {
                    ((Timer)e.getSource()).stop();
                    JOptionPane.showMessageDialog(this, 
                        "Time’s up! Revealing phase over.", 
                        "Time Up", JOptionPane.WARNING_MESSAGE);

                    endRevealingRound(); // call your reveal-end logic
                }
            }
        });

        revealingTimer.start();
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new MainFrameGame().setVisible(true));
    }

    private void homePageTextSetup() {
        // TODO Auto-generated method stub
        String text = "<html>" + 
        "<ul>" + 
            "<li>" + "The game consists of two rounds where the players will take turns who will be the setter and the guesser of the cards.</li>" + //
            "<li>" + "In Round 1, P1 will set (setting player) the 20 cards (10 pairs), then after setting, P2 will guess and match the cards (guessing player) for 60 seconds.</li>" + 
            "<ol>" + 
                "<li>" + "10 points will be awarded to the guessing player for each correct match." + "</li>" + 
                "<li>" + "After the timer, if the guessing player matched all 10 pairs, he will have a total of 100 points." + "</li>" + 
                "<li>" + "Else, the setting player will reveal the correct answer, if the the setting player revealed the wrong pair, 10 points will be awarded to the guessing player, else 10 points goes to the setting player."  + "</li>" +  
            "</ol>" + 
            "<li>" + "In Round 2, P1 will be the guessing player, and the P2 will be the setting player. Then the process of the games applies." + "</li>" + 
            "<li>" + "After the two rounds the player with the highest points wins. " + "</li>" + 
        "</ul>" + "</html>";

        gameDescriptionLbl.setText(text);
        gameDescriptionLbl.setFont(new Font("Verdana", Font.PLAIN, 12));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel HomePnl;
    private javax.swing.JButton backBtn;
    private javax.swing.JPanel cardSetupPanel;
    private javax.swing.JPanel finalPnl;
    private javax.swing.JLabel gameDescriptionLbl;
    private javax.swing.JPanel guessingBtnPnl;
    private javax.swing.JLabel guessingPlayerLblTitle;
    private javax.swing.JPanel guessingPnl;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JButton newGameBtn;
    private javax.swing.JButton newGameBtnFinal;
    private javax.swing.JPanel playSetupPnl;
    private javax.swing.JLabel player1NameFinal;
    private javax.swing.JLabel player1NameFinal1;
    private javax.swing.JLabel player1NameLbl;
    private javax.swing.JLabel player1ScoreFinal;
    private javax.swing.JLabel player1ScoreFinal1;
    private javax.swing.JLabel player1ScoreLbl;
    private javax.swing.JTextField player1TxtField;
    private javax.swing.JLabel player2NameLbl;
    private javax.swing.JLabel player2ScoreLbl;
    private javax.swing.JTextField player2TxtField;
    private javax.swing.JPanel playerSetupPnl;
    private javax.swing.JLabel playerWinnerName;
    private javax.swing.JLabel settingPlayerLbl;
    private javax.swing.JPanel settingUpPnl;
    private javax.swing.JButton startBtn;
    private javax.swing.JLabel timeLeftLbl;
    private javax.swing.JButton toGuessingBtn;
    // End of variables declaration//GEN-END:variables
}
