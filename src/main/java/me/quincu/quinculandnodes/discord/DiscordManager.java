package me.quincu.quinculandnodes.discord;

import me.quincu.quinculandnodes.QuincuLandNodes;

import java.io.IOException;

public class DiscordManager {

    private DiscordWebhook webhook;
    private boolean enabled;

    public DiscordManager(String url){
        this.enabled = false;
        try {
            this.webhook = new DiscordWebhook(url);
            sendMessage("Hello from Nodes Discord Webhook!", null);
            this.enabled = true;
        }catch (Exception e){
            QuincuLandNodes.t.getLogger().severe("Invalid Discord webhook");
        }
    }

    //Either one of these can be null but not both!
    public void sendMessage(String message, DiscordWebhook.EmbedObject embedObject){
        if (!this.enabled) return;
        this.webhook.clearEmbeds();
        this.webhook.setContent(message);
        if (embedObject != null){
            this.webhook.addEmbed(embedObject);
        }
        try {
            this.webhook.execute();
        } catch (IOException e) {
            e.printStackTrace();
            QuincuLandNodes.t.getLogger().severe("Failed to log to the discord webhook!");
        }
    }

}
