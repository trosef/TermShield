package com.termshield.dao;

import jakarta.servlet.ServletContext;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.nio.file.Path;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/** Small local user store for the assignment's form-based authentication flow. */
public class XmlUserDao {
    private static final ReentrantReadWriteLock STORE_LOCK = new ReentrantReadWriteLock(true);
    private final XmlFileSupport xml;
    private final Path usersPath;

    public XmlUserDao(ServletContext context) throws Exception {
        xml = new XmlFileSupport(context);
        usersPath = xml.configuredPath(context, "usersXmlPath");
    }

    public boolean authenticate(String username, String password) throws Exception {
        STORE_LOCK.readLock().lock();
        try {
            Document document = xml.parseUnvalidated(usersPath);
            NodeList users = document.getElementsByTagNameNS(XmlFileSupport.NS, "user");
            for (int i = 0; i < users.getLength(); i++) {
                Element user = (Element) users.item(i);
                if (username.equals(user.getAttribute("username")) && password.equals(user.getAttribute("password"))) return true;
            }
            return false;
        } finally {
            STORE_LOCK.readLock().unlock();
        }
    }

    public boolean register(String username, String password) throws Exception {
        STORE_LOCK.writeLock().lock();
        try {
            Document document = xml.parseUnvalidated(usersPath);
            NodeList users = document.getElementsByTagNameNS(XmlFileSupport.NS, "user");
            for (int i = 0; i < users.getLength(); i++) {
                if (username.equals(((Element) users.item(i)).getAttribute("username"))) return false;
            }
            Element user = document.createElementNS(XmlFileSupport.NS, "ts:user");
            user.setAttribute("username", username);
            user.setAttribute("password", password);
            document.getDocumentElement().appendChild(user);
            xml.write(document, usersPath);
            return true;
        } finally {
            STORE_LOCK.writeLock().unlock();
        }
    }
}
