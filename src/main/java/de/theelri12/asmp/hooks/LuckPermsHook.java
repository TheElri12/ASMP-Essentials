package de.theelri12.asmp.hooks;

import de.theelri12.asmp.fractions.Fraction;
import de.theelri12.asmp.main.ASMP;
import de.theelri12.asmp.main.Database;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.node.NodeType;
import net.luckperms.api.node.types.InheritanceNode;
import net.luckperms.api.node.types.SuffixNode;
import net.luckperms.api.node.types.WeightNode;

import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class LuckPermsHook {

    private static final LuckPerms LP = LuckPermsProvider.get(); //get LuckPermsProvider
    private static final Database DATABASE = ASMP.getDatabase(ASMP.getPlugin()); //get the Database

    public static CompletableFuture<Void> addParentGroup(UUID uuid, String groupName) {
        return LP.getUserManager().modifyUser(uuid, user -> user.data().add(InheritanceNode.builder(groupName).build()));
    }

    public static CompletableFuture<Void> removeParentGroup(UUID uuid, String group) {
        return LP.getUserManager().modifyUser(uuid, user -> user.data().remove((InheritanceNode.builder(group).build())));
    }

    public static CompletableFuture<Void> createClanGroup(String clanID, String clanName, Fraction fraction) {
        return LP.getGroupManager().createAndLoadGroup(clanID).thenComposeAsync(group -> { //create the LuckPerms group with clanID as its name
            group.data().add(WeightNode.builder(2).build()); //add a weight of 2
            group.data().add(SuffixNode.builder(clanName, 2).build()); //add the clanName as the suffix
            group.data().add(InheritanceNode.builder(fraction.getLPGroupName()).build()); //add the LuckPerms group of the fraction as the inheritance group

            return LP.getGroupManager().saveGroup(group);
        });
    }

    public static CompletableFuture<Void> setClanGroupSuffix(String clanID, String clanName) {
        return LP.getGroupManager().modifyGroup(clanID, group -> {
            group.data().clear(NodeType.SUFFIX::matches);
            group.data().add(SuffixNode.builder(clanName, 2).build());
        });
    }

    public static CompletableFuture<Void> changeClanGroupFraction(String clanID, Fraction newFraction) {
        return LP.getGroupManager().modifyGroup(clanID, group -> {
            group.data().clear(NodeType.INHERITANCE::matches);
            group.data().add(InheritanceNode.builder(newFraction.getLPGroupName()).build());
        });
    }

    public static CompletableFuture<Void> setClanGroupFraction(String clanID, Fraction fraction) {
        return LP.getGroupManager().modifyGroup(clanID, group -> {
            group.data().add(InheritanceNode.builder(fraction.getLPGroupName()).build());
        });
    }

    public static CompletableFuture<Void> removeGroup(String groupName) {
        return LP.getGroupManager().loadGroup(groupName).thenCompose(optGroup -> {
            if (optGroup.isPresent()) {
                return LP.getGroupManager().deleteGroup(optGroup.get());
            }
            return CompletableFuture.completedFuture(null);
        });
    }


}
