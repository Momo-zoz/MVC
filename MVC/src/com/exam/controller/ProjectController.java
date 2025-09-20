package com.exam.controller;

import com.exam.csv.ProjectRepo;
import com.exam.csv.RewardRepo;
import com.exam.csv.StretchGoalRepo;
import com.exam.model.Project;
import com.exam.model.RewardTier;
import com.exam.model.StretchGoal;

import java.util.*;
import java.util.stream.Collectors;

public class ProjectController {
    private final ProjectRepo projects;
    private final RewardRepo rewards;
    private final StretchGoalRepo stretches;

    public ProjectController(ProjectRepo p, RewardRepo r, StretchGoalRepo s){
        this.projects=p; this.rewards=r; this.stretches=s;
    }

    public List<Project> list(String q, String category, String sortKey){
        List<Project> list = projects.findAll();
        if (q!=null && !q.isBlank()){
            String s = q.toLowerCase();
            list = list.stream().filter(p -> p.name.toLowerCase().contains(s)).collect(Collectors.toList());
        }
        if (category!=null && !category.isBlank() && !"All".equalsIgnoreCase(category)){
            String c = category.trim();
            list = list.stream().filter(p -> c.equals(p.category)).collect(Collectors.toList());
        }
        Comparator<Project> cmp;
        if ("top".equalsIgnoreCase(sortKey)){
            cmp = Comparator.comparingInt((Project p) -> p.currentAmount).reversed();
        } else if ("new".equalsIgnoreCase(sortKey)){
            cmp = Comparator.comparingInt((Project p)->p.id).reversed();
        } else {
            // default: deadline ascending (closing soon)
            cmp = Comparator.comparing(p -> p.deadline);
        }
        list.sort(cmp);
        return list;
    }

    public Set<String> categories(){
        return projects.findAll().stream().map(p -> p.category).collect(Collectors.toCollection(TreeSet::new));
    }

    public Project find(int id){ return projects.find(id); }
    public List<RewardTier> rewardTiers(int projectId){ return rewards.byProject(projectId); }
    public List<StretchGoal> stretchGoals(int projectId){ return stretches.byProject(projectId); }

    public void updateProjects(List<Project> list){ projects.saveAll(list); }
    public void updateRewards(List<RewardTier> list){ rewards.saveAll(list); }
    public List<Project> all(){ return projects.findAll(); }
}
