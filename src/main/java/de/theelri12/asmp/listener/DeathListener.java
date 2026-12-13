package de.theelri12.asmp.listener;

import de.theelri12.asmp.main.ASMP;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Objects;

public class DeathListener implements Listener {

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getPlayer();
        Player killer = player.getKiller();

        Particle.DustOptions dustOptions = new Particle.DustOptions(Color.fromRGB(128, 26, 26), 1f);
        Particle.DUST.builder()
                .location(player.getLocation()
                        .add(0, 0.5, 0))
                .count(200)
                .offset(0.3, 0.5, 0.3)
                .data(dustOptions)
                .receivers(64, true)
                .spawn()
        ;

        if (killer != null) {
            Collection<? extends Player> onlinePlayers = Bukkit.getOnlinePlayers();

            Bukkit.getServer().sendActionBar(MiniMessage.miniMessage().deserialize("<red>☠ <b>" + player.getName() + "</b> wurde von<red> <dark_red><b>" + killer.getName() + "</b></dark_red><red> getötet ☠</red>"));

            for (Player currentPlayer : onlinePlayers) {
                currentPlayer.playSound(currentPlayer, Sound.ENTITY_WITHER_SPAWN, SoundCategory.MASTER, 1f, 1f);
            }
            Particle.TOTEM_OF_UNDYING.builder()
                    .location(player.getLocation()
                            .add(0, 1, 0))
                    .count(1000)
                    .offset(0.3, 0.3, 0.3)
                    .speed(1)
                    .spawn()
            ;

            String playerIP = Objects.requireNonNull(player.getAddress()).getAddress().getHostAddress();

            Bukkit.getScheduler().runTaskAsynchronously(ASMP.getPlugin(), () -> {
                ZoneId playersTimezone = ZoneId.of("Europe/Berlin");
                try {
                    HttpClient httpClient = HttpClient.newHttpClient();
                    HttpRequest httpRequest = HttpRequest.newBuilder()
                            .uri(URI.create("http://ip-api.com/line/" + playerIP + "?fields=timezone"))
                            .build();

                    HttpResponse<String> httpResponse = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
                    String timezoneFromIP = httpResponse.body().trim();

                    if (!timezoneFromIP.isEmpty()) {
                        playersTimezone = ZoneId.of(timezoneFromIP);
                    }
                } catch (Exception ignored) {}

                LocalTime futureTime = LocalTime.now(playersTimezone).plusMinutes(10L);
                String formattedFutureTime = futureTime.format(DateTimeFormatter.ofPattern("HH:mm"));

                Bukkit.getScheduler().runTask(ASMP.getPlugin(), () -> {
                    player.ban(
                            LegacyComponentSerializer.legacySection().serialize(MiniMessage.miniMessage().deserialize("<red>Du wurdest von <dark_red>" + killer.getName() + "</dark_red> getötet.</red>" +
                                    "<br><gold>Komme in 10 Minuten, um " + formattedFutureTime + ", wieder")),
                            Duration.ofMinutes(10L),
                            "ASMP Death-Ban",
                            true
                    );
                });
            });


        }
    }

}
