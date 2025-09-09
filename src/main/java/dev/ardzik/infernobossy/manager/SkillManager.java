package dev.ardzik.infernobossy.manager;

import dev.ardzik.infernobossy.BossPlugin;
import dev.ardzik.infernobossy.boss.skill.Skill;
import dev.ardzik.infernobossy.boss.skill.impl.AoeEffectSkill;
import dev.ardzik.infernobossy.boss.skill.impl.HomingSoulSkill;
import dev.ardzik.infernobossy.boss.skill.impl.KnockbackSkill;
import org.spongepowered.configurate.ConfigurationNode;
import java.util.ArrayList;
import java.util.List;

public class SkillManager {
    private final BossPlugin plugin;
    public SkillManager(BossPlugin plugin) { this.plugin = plugin; }

    public List<Skill> parseSkills(List<? extends ConfigurationNode> skillNodes) {
        List<Skill> skills = new ArrayList<>();
        if (skillNodes == null) return skills;
        for (ConfigurationNode skillNode : skillNodes) {
            String actionType = skillNode.node("action", "type").getString();
            if (actionType == null) continue;

            Skill skill = switch (actionType.toUpperCase()) {
                case "AOE_EFFECT" -> new AoeEffectSkill(skillNode);
                case "KNOCKBACK" -> new KnockbackSkill(skillNode);
                case "HOMING_SOUL" -> new HomingSoulSkill(skillNode);
                default -> null;
            };

            if (skill != null) skills.add(skill);
        }
        return skills;
    }
}