/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package com.ddm.common.server.common.utils;

import bsh.EvalError;
import bsh.Interpreter;
import bsh.NameSpace;

import java.io.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 *
 * 
 */
public class CommCmdString {

    private final Interpreter it;
    private Thread workThread;
    private String defaultImports = "import com.mg.server.common.conf.*; import com.mg.server.common.utils.*; import com.mg.server.common.mgr.*; import com.mg.server.common.db.*; "
            + "import com.mg.server.common.db.game.*; import com.mg.server.common.db.game.bo.*; import com.mg.server.common.db.game.create.*; import com.mg.server.common.db.log.*; "
            + "import com.mg.server.common.db.log.create.*; import com.mg.server.common.data.ref.*; import com.mg.server.utils.*; import com.mg.server.utils.collections.*; "
            + "import com.mg.server.common.async.*;"
            + "import com.mg.server.framework.*; import com.mg.server.framework.telnet.*; import com.mg.server.framework.session.*; import com.mg.server.framework.protocol.*;";

    private String scriptPath = "";

    public CommCmdString(boolean interactive) {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        it = new Interpreter(br, System.out, System.err, interactive);
    }

    public CommCmdString(Reader in, PrintStream out, PrintStream err, boolean interactive, NameSpace namespace) {
        it = new Interpreter(in, out, err, interactive, namespace);
    }

    // <editor-fold defaultstate="collapsed" desc="Interpreter委托函数">
    public void run() {
        try {
            it.run();
        } catch (Throwable ex) {
            it.getErr().println(ex);
        }
    }

    public Object source(String filename, NameSpace nameSpace) {
        try {
            return it.source(filename, nameSpace);
        } catch (FileNotFoundException ex) {
            it.getErr().println(ex);
        } catch (EvalError | IOException ex) {
            it.getErr().println(ex);
        }
        return null;
    }

    public Object source(String filename) {
        try {
            return it.source(filename);
        } catch (FileNotFoundException ex) {
            it.getErr().println(ex);
        } catch (EvalError | IOException ex) {
            it.getErr().println(ex);
        }
        return null;
    }

    public Object eval(String statements) {
        try {
            // check
            String filterdCmd = statements.trim().toLowerCase();
            int foundExit = filterdCmd.indexOf("exit");
            if (foundExit >= 0) {
                Pattern pName = Pattern.compile("exit[\\s]?([\\s]?)[\\s]?");
                Matcher matcherName = pName.matcher(filterdCmd);
                if (matcherName.find()) {
                    String res = "exit() not allowed!\n";
                    return res;
                }
            }

            return it.eval(statements);
        } catch (LinkageError | EvalError ex) {
            it.getErr().println(ex);
            return ex;
        }
    }

    public Object eval(String statements, NameSpace nameSpace) {
        try {
            return it.eval(statements, nameSpace);
        } catch (LinkageError | EvalError ex) {
            it.getErr().println(ex);
        }
        return null;
    }

    public Reader getIn() {
        return it.getIn();
    }

    public PrintStream getOut() {
        return it.getOut();
    }

    public PrintStream getErr() {
        return it.getErr();
    }

    public final void println(Object o) {
        it.println(o);
    }

    public final void print(Object o) {
        it.print(o);
    }

    public Object get(String name) {
        try {
            return it.get(name);
        } catch (LinkageError | EvalError ex) {
            it.getErr().println(ex);
        }
        return null;
    }

    public void set(String name, Object value) {
        try {
            it.set(name, value);
        } catch (LinkageError | EvalError ex) {
            it.getErr().println(ex);
        }
    }

    public void set(String name, long value) throws EvalError {
        try {
            it.set(name, value);
        } catch (LinkageError | EvalError ex) {
            it.getErr().println(ex);
        }
    }

    public void set(String name, int value) throws EvalError {
        try {
            it.set(name, value);
        } catch (LinkageError | EvalError ex) {
            it.getErr().println(ex);
        }
    }

    public void set(String name, double value) throws EvalError {
        try {
            it.set(name, value);
        } catch (LinkageError | EvalError ex) {
            it.getErr().println(ex);
        }
    }

    public void set(String name, float value) throws EvalError {
        try {
            it.set(name, value);
        } catch (LinkageError | EvalError ex) {
            it.getErr().println(ex);
        }
    }

    public void set(String name, boolean value) throws EvalError {
        try {
            it.set(name, value);
        } catch (LinkageError | EvalError ex) {
            it.getErr().println(ex);
        }
    }

    public void unset(String name) throws EvalError {
        try {
            it.unset(name);
        } catch (LinkageError | EvalError ex) {
            it.getErr().println(ex);
        }
    }

    public static void redirectOutputToFile(String filename) {
        Interpreter.redirectOutputToFile(filename);
    }

    public void setStrictJava(boolean b) {
        it.setStrictJava(b);
    }

    public boolean getStrictJava() {
        return it.getStrictJava();
    }

    public String getSourceFileInfo() {
        return it.getSourceFileInfo();
    }

    public void setOut(PrintStream out) {
        it.setOut(out);
    }

    public void setErr(PrintStream err) {
        it.setErr(err);
    }

    public void setShowResults(boolean showResults) {
        it.setShowResults(showResults);
    }

    public boolean getShowResults() {
        return it.getShowResults();
    }

    // </editor-fold>
    public String getDefaultImports() {
        return defaultImports;
    }

    /**
     * 设置默认导入
     *
     * @param defaultImports
     *            By default, common Java core and extension packages are
     *            imported for you. They are, in the order in which they are
     *            imported: javax.swing.event javax.swing java.awt.event
     *            java.awt java.net java.util java.io java.lang Two BeanShell
     *            package classes are also imported by default: bsh.EvalError
     *            bsh.Interpreter
     */
    public void setDefaultImports(String defaultImports) {
        this.defaultImports = defaultImports;
    }

    public void setScriptPath(String scripts) {
        scriptPath = scripts;
    }

    public void reloadCommands() {
        try {
            if (defaultImports != null && !defaultImports.isEmpty()) {
                it.getOut().print("bsh: " + defaultImports + "\r\n");
                it.eval(defaultImports);
                it.set("cmdline", this);
            }
            this.loadCommands(scriptPath);
        } catch (LinkageError | EvalError ex) {
            it.getErr().print("bsh: import defaults error:" + ex.toString() + "\r\n");
        }
    }

    public void start() {
        stop();

        reloadCommands();

        workThread = new CommCmdStringThread(it);
        workThread.start();
    }

    public int loadCommands(String path) {
        try {
            File dirs = new File(path);
            if (dirs.exists()) {
                File[] files = dirs.listFiles(new FileFilter() {
                    @Override
                    public boolean accept(File pathname) {
                        return (pathname.getName().endsWith(".bsh"));
                    }
                });

                for (File f : files) {
                    try {
                        it.source(f.getPath());
                    } catch (LinkageError | EvalError e) {
                        it.getErr().println(e);
                    }
                }
                return files.length;
            }
        } catch (IOException e) {
            it.getErr().println(e);
        }
        return 0;
    }

    public void stop() {
        if (workThread != null) {
            try {
                it.getIn().close();
            } catch (IOException ex) {
                it.getErr().println(ex);
            }
            workThread = null;
        }
    }

    class CommCmdStringThread extends Thread {

        private Runnable target = null;

        public CommCmdStringThread(Runnable target) {
            super(target, "CommCmdString:bsh");
            this.target = target;
        }

        public CommCmdStringThread(Runnable target, String name) {
            super(target, name);
            this.target = target;
        }

        @Override
        public void run() {
            do {
                try {
                    if (this.target != null) {
                        this.target.run();
                    }
                    break;
                } // To change body of generated methods, choose Tools |
                  // Templates.
                catch (LinkageError ex) {
                    it.getErr().println(ex);
                } catch (Throwable ex) {
                    it.getErr().println(ex);
                    throw ex;
                }
            } while (true);
        }

    }

}
