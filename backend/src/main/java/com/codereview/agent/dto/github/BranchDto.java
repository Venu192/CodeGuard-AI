package com.codereview.agent.dto.github;

public class BranchDto {
    private String name;
    private String commitSha;
    private boolean isProtected;

    public BranchDto() {}

    public BranchDto(String name, String commitSha, boolean isProtected) {
        this.name = name;
        this.commitSha = commitSha;
        this.isProtected = isProtected;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCommitSha() { return commitSha; }
    public void setCommitSha(String commitSha) { this.commitSha = commitSha; }

    public boolean isProtected() { return isProtected; }
    public void setProtected(boolean isProtected) { this.isProtected = isProtected; }
}
