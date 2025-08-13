package com.ddm.server.business.gmcmd.cmd;

import com.ddm.server.business.player.Player;

import java.util.HashMap;
import java.util.Map;

public class Commander {
    private String name;
    private String comment;
    private Map<String, Command> commands;

    public Commander(com.ddm.server.business.gmcmd.annotation.Commander annotation) {
        name = annotation.name();
        comment = annotation.comment();
        commands = new HashMap<>();
    }

    public String getName() {
        return name;
    }

    public String run(Player player, String cmdname, String[] args) throws Exception {
        Command command = commands.get(cmdname);
        if (command == null) {
            return "command[" + cmdname + "] not found in commander[" + this.name + "]";
        }
        return command.run(player, args);
    }

    public String getHelp() {
        StringBuilder sBuilder = new StringBuilder("");
        for (Command command : commands.values()) {
            sBuilder.append(command.toString()).append("\n");
        }
        return sBuilder.toString();
    }

    public String toString() {
        return name + " : " + comment;
    }

    public void addCommand(Command command) {
        commands.put(command.getName(), command);
    }
}