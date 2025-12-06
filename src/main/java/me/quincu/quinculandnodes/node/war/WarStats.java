package me.quincu.quinculandnodes.node.war;

public class WarStats {

    private int attackerCaptures;
    private int defenderCaptures;
    private int attackerKills;
    private int defenderKills;
    private int attackerMines;
    private int defenderMines;

    public WarStats(){
        this.attackerCaptures = 0;
        this.defenderCaptures = 0;
        this.attackerKills = 0;
        this.defenderKills = 0;
        this.attackerMines = 0;
        this.defenderMines = 0;
    }

    public int getAttackerCaptures() {
        return attackerCaptures;
    }

    public int getAttackerKills() {
        return attackerKills;
    }

    public int getAttackerMines() {
        return attackerMines;
    }

    public int getDefenderCaptures() {
        return defenderCaptures;
    }

    public int getDefenderKills() {
        return defenderKills;
    }

    public int getDefenderMines() {
        return defenderMines;
    }

    public void addMine(WarTeam warTeam){
        if (warTeam == WarTeam.DEFENDER){
            this.defenderMines++;
        }else if (warTeam == WarTeam.ATTACKER){
            this.attackerMines++;
        }
    }

    public void addCap(WarTeam warTeam){
        if (warTeam == WarTeam.DEFENDER){
            this.defenderCaptures++;
        }else if (warTeam == WarTeam.ATTACKER){
            this.attackerCaptures++;
        }
    }

    public void addKill(WarTeam warTeam){
        if (warTeam == WarTeam.DEFENDER){
            this.defenderKills++;
        }else if (warTeam == WarTeam.ATTACKER){
            this.attackerKills++;
        }
    }

    public int getDefenderPoints(){
        return (this.defenderKills * KILL_POINTS) + (this.defenderCaptures * CAPTURE_POINTS) + (this.defenderMines * MINE_POINTS);
    }

    public int getAttackerPoints(){
        return (this.attackerKills * KILL_POINTS) + (this.attackerCaptures * CAPTURE_POINTS) + (this.attackerMines * MINE_POINTS);
    }

    private void setAttackerCaptures(int attackerCaptures) {
        this.attackerCaptures = attackerCaptures;
    }

    private void setAttackerKills(int attackerKills) {
        this.attackerKills = attackerKills;
    }

    private void setAttackerMines(int attackerMines) {
        this.attackerMines = attackerMines;
    }

    private void setDefenderCaptures(int defenderCaptures) {
        this.defenderCaptures = defenderCaptures;
    }

    private void setDefenderKills(int defenderKills) {
        this.defenderKills = defenderKills;
    }

    private void setDefenderMines(int defenderMines) {
        this.defenderMines = defenderMines;
    }

    @Override
    public String toString(){
        return this.attackerCaptures + ":" + this.attackerMines + ":" + this.attackerKills + ":" + this.defenderCaptures + ":" + this.defenderMines + ":" + this.defenderKills;
    }

    public static WarStats fromString(String s){
        String[] data = s.split(":");
        WarStats warStats = new WarStats();
        warStats.setAttackerCaptures(Integer.parseInt(data[0]));
        warStats.setAttackerMines(Integer.parseInt(data[1]));
        warStats.setAttackerKills(Integer.parseInt(data[2]));
        warStats.setDefenderCaptures(Integer.parseInt(data[3]));
        warStats.setDefenderMines(Integer.parseInt(data[4]));
        warStats.setDefenderKills(Integer.parseInt(data[5]));
        return warStats;
    }

    public static final int CAPTURE_POINTS = 15;
    public static final int KILL_POINTS = 2;
    public static final int MINE_POINTS = 6;
    public static final int MAX_CAPS = 2;
    public static final long CAP_COOLDOWN_MS = 1000L * 12L;
    //public static final long CAP_TIME_MS = 1000L * 110L;
    public static final long CAP_TIME_MS = 1000L * 105L;
    public static final long WAR_DURATION = 1000L * 60L * 30L;

}
