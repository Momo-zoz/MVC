package com.exam;

import com.exam.csv.*;
import com.exam.controller.*;
import com.exam.model.User;
import com.exam.view.*;

import javax.swing.*;
import java.time.LocalDate;
import java.util.*;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            String dataDir = "data";
            FileDb db = new FileDb(dataDir);
            db.ensureDir();
            seedIfEmpty(db);

            UserRepo userRepo = new UserRepo(db);
            ProjectRepo projectRepo = new ProjectRepo(db);
            RewardRepo rewardRepo = new RewardRepo(db);
            PledgeRepo pledgeRepo = new PledgeRepo(db);
            StretchGoalRepo stretchRepo = new StretchGoalRepo(db);

            AuthController auth = new AuthController(userRepo);
            ProjectController projects = new ProjectController(projectRepo, rewardRepo, stretchRepo);
            PledgeController pledges = new PledgeController(pledgeRepo, projectRepo, rewardRepo);

            LoginView login = new LoginView(auth);
            login.setOnSuccess((User u) -> { new ProjectListView(projects, pledges, u).setVisible(true); });
            login.setVisible(true);
        });
    }

    private static void seedIfEmpty(FileDb db){
        if (!db.exists("users.csv")){
            List<String[]> rows = new ArrayList<>();
            for (int i=1;i<=10;i++){
                rows.add(new String[]{ String.valueOf(i), "user"+i, "1234" });
            }
            db.writeAll("users.csv", rows);
        }
        if (!db.exists("projects.csv")){
            List<String[]> rows = new ArrayList<>();
            rows.add(new String[]{ "10000001","AI Robot Car","Tech","100000", LocalDate.now().plusDays(30).toString(),"0"});
            rows.add(new String[]{ "10000002","Green School Garden","Community","50000", LocalDate.now().plusDays(25).toString(),"0"});
            rows.add(new String[]{ "10000003","Indie Game Jam","Games","120000", LocalDate.now().plusDays(40).toString(),"0"});
            rows.add(new String[]{ "10000004","STEM Lab Upgrade","Education","80000", LocalDate.now().plusDays(20).toString(),"0"});
            rows.add(new String[]{ "10000005","School Podcast","Media","30000", LocalDate.now().plusDays(15).toString(),"0"});
            rows.add(new String[]{ "10000006","Library Renovation","Community","150000", LocalDate.now().plusDays(60).toString(),"0"});
            rows.add(new String[]{ "10000007","Drone Club","Tech","90000", LocalDate.now().plusDays(18).toString(),"0"});
            rows.add(new String[]{ "10000008","Esports Arena","Games","200000", LocalDate.now().plusDays(35).toString(),"0"});
            db.writeAll("projects.csv", rows);
        }
        if (!db.exists("reward_tiers.csv")){
            List<String[]> rows = new ArrayList<>();
            int id=1;
            for (int pid=10000001; pid<=10000008; pid++){
                rows.add(new String[]{ String.valueOf(id++), String.valueOf(pid), "Supporter", "100", "200" });
                rows.add(new String[]{ String.valueOf(id++), String.valueOf(pid), "Backer", "500", "100" });
                rows.add(new String[]{ String.valueOf(id++), String.valueOf(pid), "VIP", "2000", "20" });
            }
            db.writeAll("reward_tiers.csv", rows);
        }
        if (!db.exists("stretch_goals.csv")){
            List<String[]> rows = new ArrayList<>();
            int id=1;
            for (int pid=10000001; pid<=10000008; pid++){
                rows.add(new String[]{ String.valueOf(id++), String.valueOf(pid), "120000", "Bonus stickers" });
                rows.add(new String[]{ String.valueOf(id++), String.valueOf(pid), "150000", "Extra workshop" });
                rows.add(new String[]{ String.valueOf(id++), String.valueOf(pid), "200000", "Extended features" });
            }
            db.writeAll("stretch_goals.csv", rows);
        }
        if (!db.exists("pledges.csv")){
            List<String[]> rows = new ArrayList<>();
            rows.add(new String[]{ "1","1","10000001", java.time.LocalDateTime.now().minusDays(1).toString(), "50","", "0" });
            rows.add(new String[]{ "2","2","10000001", java.time.LocalDateTime.now().minusHours(10).toString(), "500","2", "1" });
            db.writeAll("pledges.csv", rows);
            // reflect accepted pledge to project and quota
            var projects = new ProjectRepo(db).findAll();
            for (var p : projects){
                if (p.id==10000001){ p.currentAmount += 500; }
            }
            new ProjectRepo(db).saveAll(projects);
            var rewards = new RewardRepo(db).findAll();
            for (var r : rewards){
                if (r.id==2){ r.quota = Math.max(0, r.quota-1); }
            }
            new RewardRepo(db).saveAll(rewards);
        }
    }
}
