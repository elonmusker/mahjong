package com.ddm.server.business.gmcmd.cmd;

import BaseCommon.CommClass;
import com.ddm.common.server.common.CommLogD;
import com.ddm.server.business.player.Player;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * 不是你的模块，请咨询作者，弄清楚逻辑再动
 * 

 * @date 2016年1月12日
 */
public class CommandMgr {

    private Map<String, Commander> commanders = new HashMap<>();

    private static CommandMgr _instance = new CommandMgr();

    public static CommandMgr getInstance() {
        return _instance;
    }

    public void init() {
        Set<Class<?>> clazzs = CommClass.getClasses("business.gmcmd.cmds");
        for (Class<?> clazz : clazzs) {
            com.ddm.server.business.gmcmd.annotation.Commander aCommander = clazz.getAnnotation(com.ddm.server.business.gmcmd.annotation.Commander.class);
            if (aCommander == null) {
                continue;
            }
            Object excuter = null;
            try {
                excuter = clazz.newInstance();
            } catch (Exception e) {
                continue;
            }
            Commander commander = new Commander(aCommander);
            for (Method m : clazz.getMethods()) {
                com.ddm.server.business.gmcmd.annotation.Command aCommand = m.getAnnotation(com.ddm.server.business.gmcmd.annotation.Command.class);
                if (aCommand == null) {
                    continue;
                }
                Command command = new Command(aCommand, m, excuter);
                commander.addCommand(command);
            }
            commanders.put(commander.getName().toLowerCase(), commander);
        }
    }

    public String run(Player player, String cmdline) {
        if (cmdline == null) {
            return "null command";
        }
        cmdline = cmdline.trim();
        if (cmdline.isEmpty() || cmdline.equalsIgnoreCase("help")) {
            return getHelp();
        }
        String[] args = cmdline.split("\\s+");
        Commander commander = commanders.get(args[0].toLowerCase());
        if (commander == null) {
            return "commander[" + args[0] + "] not found";
        }
        if (args.length < 2) {
            return commander.getHelp();
        }
        String cmd = args[1].toLowerCase();
        if (cmd.equalsIgnoreCase("help")) {
            return commander.getHelp();
        }
        try {
            return commander.run(player, cmd, Arrays.copyOfRange(args, 2, args.length));
        } catch (Exception e) {
            CommLogD.warn("error occurs while running command:{}", cmdline, e);
            return "error occurs while running command";
        }
    }

    private String getHelp() {
        StringBuilder sBuilder = new StringBuilder("");
        for (Commander commander : commanders.values()) {
            sBuilder.append(commander.toString()).append("\n");
        }
        return sBuilder.toString();
    }
}
