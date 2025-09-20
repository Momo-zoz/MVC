package com.exam.view;

import com.exam.controller.ProjectController;
import com.exam.controller.PledgeController;
import com.exam.model.Project;
import com.exam.model.RewardTier;
import com.exam.model.StretchGoal;
import com.exam.model.User;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ProjectDetailView extends JFrame {
    private final ProjectController projects;
    private final PledgeController pledges;
    private final User user;
    private final int projectId;

    private JLabel lbProgress, lbDeadline, lbName;
    private JComboBox<RewardTier> cbRewards;
    private JTextField tfAmount;
    private JTextArea stretchArea;

    public ProjectDetailView(ProjectController projects, PledgeController pledges, User user, int projectId){
        super("Project Detail");
        this.projects=projects; this.pledges=pledges; this.user=user; this.projectId=projectId;
        setSize(680,520); setLocationRelativeTo(null);
        build(); load();
    }

    private void build(){
        var panel = new JPanel(new BorderLayout());
        var info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        lbName = new JLabel(" "); lbName.setFont(lbName.getFont().deriveFont(Font.BOLD, 18f));
        lbProgress = new JLabel(" ");
        lbDeadline = new JLabel(" ");
        info.add(lbName); info.add(lbProgress); info.add(lbDeadline);

        var pledgePane = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tfAmount = new JTextField(8);
        cbRewards = new JComboBox<>();
        cbRewards.addItem(null);
        var btn = new JButton("Pledge");
        pledgePane.add(new JLabel("Amount:")); pledgePane.add(tfAmount);
        pledgePane.add(new JLabel("Reward:")); pledgePane.add(cbRewards);
        pledgePane.add(btn);

        stretchArea = new JTextArea(8, 56);
        stretchArea.setEditable(false);
        var stretchPanel = new JPanel(new BorderLayout());
        stretchPanel.add(new JLabel("Stretch Goals (✅ unlocked / 🔒 locked)"), BorderLayout.NORTH);
        stretchPanel.add(new JScrollPane(stretchArea), BorderLayout.CENTER);

        panel.add(info, BorderLayout.NORTH);
        panel.add(pledgePane, BorderLayout.CENTER);
        panel.add(stretchPanel, BorderLayout.SOUTH);
        setContentPane(panel);

        btn.addActionListener(e -> {
            RewardTier r = (RewardTier) cbRewards.getSelectedItem();
            Integer rewardId = r==null? null : r.id;
            int amount;
            try { amount = Integer.parseInt(tfAmount.getText().trim()); }
            catch (Exception ex){ JOptionPane.showMessageDialog(this, "Invalid amount"); return; }
            String result = pledges.createPledge(user.id, projectId, amount, rewardId);
            JOptionPane.showMessageDialog(this, result);
            load();
        });
    }

    private void load(){
        Project p = projects.find(projectId);
        if (p==null){ dispose(); return; }
        setTitle(p.name);
        lbName.setText(p.name + " — " + p.category);
        lbProgress.setText("Progress: " + p.currentAmount + " / " + p.goalAmount + " (" + p.progressPercent() + "%)");
        lbDeadline.setText("Deadline: " + p.deadline);

        cbRewards.removeAllItems();
        cbRewards.addItem(null);
        List<RewardTier> rewards = projects.rewardTiers(projectId);
        for (RewardTier r : rewards) cbRewards.addItem(r);

        List<StretchGoal> sgs = projects.stretchGoals(projectId);
        StringBuilder sb = new StringBuilder();
        for (StretchGoal sg : sgs){
            boolean unlocked = p.currentAmount >= sg.threshold;
            sb.append(unlocked? "✅ " : "🔒 ")
              .append("฿").append(sg.threshold).append(" — ").append(sg.description).append("\n");
        }
        stretchArea.setText(sb.toString());
    }
}
