package nonprofit.controller;

import java.util.List;

import nonprofit.facade.NotificationFacade;

// Controller linking the Notifications tab to NotificationFacade.
public class NotificationPanelController {
    public static final String[] CHANNELS = NotificationFacade.CHANNELS;
    public static final String[] AUDIENCES = NotificationFacade.AUDIENCES;

    private final NotificationFacade facade;

    public NotificationPanelController(NotificationFacade facade) {
        this.facade = facade;
    }

    public List<String> send(String audience, String customRecipient, String channel, String message) {
        return facade.send(audience, customRecipient, channel, message);
    }
}
