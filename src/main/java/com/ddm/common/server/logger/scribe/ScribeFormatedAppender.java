package com.ddm.common.server.logger.scribe;//package com.ddm.common.server.logger.scribe;
//
//import ch.qos.logback.classic.spi.ILoggingEvent;
//import ch.qos.logback.core.OutputStreamAppender;
//
//import java.io.ByteArrayOutputStream;
//
///**
//
// *
// */
//public class ScribeFormatedAppender extends OutputStreamAppender<ILoggingEvent> {
//    private String host;
//    private int port;
//    private String encoding;
//    ScribeTransfer _scribeTransfer;
//    private ByteArrayOutputStream _byteOutStream = new ByteArrayOutputStream();
//
//    public ScribeFormatedAppender() {
//        setOutputStream(_byteOutStream);
//    }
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
//    @Override
//    public void start() {
//        super.start();
//        synchronized (this) {
//            try {
//                encoder.init(_byteOutStream);
//                _scribeTransfer = new ScribeTransfer();
//                _scribeTransfer.setHost(getHost());
//                _scribeTransfer.setPort(getPort());
//                _scribeTransfer.setEncoding(getEncoding());
//                _scribeTransfer.start();
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        }
//    }
//
//    @Override
//    public void append(ILoggingEvent event) {
//        try {
//            encoder.doEncode(event);
//            String str = _byteOutStream.toString();
//            _byteOutStream.reset();
//            _scribeTransfer.append(str);
//        } catch (Exception e) {
//            e.printStackTrace();
//            return;
//        }
//
//    }
//
//}
