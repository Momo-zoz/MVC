package com.exam.csv;

import com.exam.model.StretchGoal;
import java.util.*;

public class StretchGoalRepo {
    private final FileDb db;
    private final String file = "stretch_goals.csv";

    public StretchGoalRepo(FileDb db){ this.db=db; }

    public List<StretchGoal> byProject(int projectId){
        List<StretchGoal> out = new ArrayList<>();
        for (String[] r : db.readAll(file)){
            if (r.length < 4) continue;
            StretchGoal s = new StretchGoal();
            s.id = Integer.parseInt(r[0]);
            s.projectId = Integer.parseInt(r[1]);
            s.threshold = Integer.parseInt(r[2]);
            s.description = r[3];
            if (s.projectId == projectId) out.add(s);
        }
        out.sort(Comparator.comparingInt(a -> a.threshold));
        return out;
    }

    public List<StretchGoal> findAll(){
        List<StretchGoal> out = new ArrayList<>();
        for (String[] r : db.readAll(file)){
            if (r.length < 4) continue;
            StretchGoal s = new StretchGoal();
            s.id = Integer.parseInt(r[0]);
            s.projectId = Integer.parseInt(r[1]);
            s.threshold = Integer.parseInt(r[2]);
            s.description = r[3];
            out.add(s);
        }
        return out;
    }

    public void saveAll(List<StretchGoal> list){
        List<String[]> rows = new ArrayList<>();
        for (StretchGoal s : list){
            rows.add(new String[]{
                String.valueOf(s.id),
                String.valueOf(s.projectId),
                String.valueOf(s.threshold),
                s.description
            });
        }
        db.writeAll(file, rows);
    }
}
