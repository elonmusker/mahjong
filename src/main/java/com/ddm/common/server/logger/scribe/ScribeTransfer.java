package com.ddm.common.server.logger.scribe;//package com.ddm.common.server.logger.scribe;
//
//import org.apache.thrift.TException;
//import org.apache.thrift.protocol.TBinaryProtocol;
//import org.apache.thrift.transport.TFramedTransport;
//import org.apache.thrift.transport.TSocket;
//
//import java.net.Socket;
//import java.util.ArrayList;
//import java.util.List;
//
//public class ScribeTransfer {
//
//    private String host;
//    private int port;
//    private String encoding;
//
//    private List<LogEntry> logEntries;
//
//    private Scribe.Client client;
//    private TFramedTransport transport;
//    private TSocket tSocket;
//
//    public String getHost() {
//        return host;
//    }
//
//    public void setHost(String host) {
//        this.host = host;
//    }
//
//    public int getPort() {
//        return port;
//    }
//
//    public void setPort(int port) {
//        this.port = port;
//    }
//
//    public String getEncoding() {
//        return encoding;
//    }
//
//    public void setEncoding(String encoding) {
//        this.encoding = encoding;
//    }
//
//    public void start() {
//        try {
//            synchronized (this) {
//                logEntries = new ArrayList<LogEntry>(1);
//                tSocket = new TSocket(new Socket(host, port));
//                transport = new TFramedTransport(tSocket);
//                TBinaryProtocol protocol = new TBinaryProtocol(transport, false, false);
//                client = new Scribe.Client(protocol, protocol);
//            }
//        } catch (Exception e) {
//            System.err.println(String.format("Scribe connnect to %s :%d failed ", host, port));
//            e.printStackTrace();
//        }
//    }
//
//    public void append(String sFormatedLog) {
//        synchronized (this) {
//            try {
//                if (tSocket == null) {
//                    return;
//                }
//                if (!tSocket.isOpen()) {
//                    System.out.println("Scribe connnect closed try again.");
//                    this.start();
//                }
//                if (sFormatedLog.isEmpty()) {
//                    return;
//                }
//                String[] msg = sFormatedLog.split("\\|", 2);
//                LogEntry entry = new LogEntry(msg[0], msg[1]);
//                logEntries.add(entry);
//                client.Log(logEntries);
//            } catch (TException e) {
//                e.printStackTrace();
//                try {
//                    System.out.println("TException Scribe connnect closed try again.");
//                    this.start();
//                    client.Log(logEntries);
//                } catch (Exception e1) {
//                    e.printStackTrace();
//                }
//            } finally {
//                if (null != logEntries) {
//                    logEntries.clear();
//                }
//            }
//        }
//    }
//
//    public void stop() {
//        if (transport != null) {
//            transport.close();
//        }
//    }
//}
