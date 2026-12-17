package me.killstreak;

import java.util.UUID;

/** بيانات اللاعب وقواعد العد */
public class Stats {
    public int kills;
    public int streak;
    public UUID lastVictim;
    public int inRow;        // عدد المرات ورا بعض لنفس الشخص
    public long blockedUntil; // وقت انتهاء الحظر بالمللي ثانية

    /** بيرجع true لو الكيل اتحسب */
    public boolean kill(UUID victim, long now, int limit, long cooldownMillis) {
        if (!victim.equals(lastVictim)) {
            lastVictim = victim;
            inRow = 0;
            blockedUntil = 0;
        } else if (inRow >= limit) {
            if (now < blockedUntil) return false;
            inRow = 0;
        }
        inRow++;
        if (inRow >= limit) blockedUntil = now + cooldownMillis;
        kills++;
        streak++;
        return true;
    }
}
