package com.termshield.dao;

import com.termshield.model.Quote;
import jakarta.servlet.ServletContext;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/** Thread-safe CRUD repository for the XSD-validated saved-quote XML store. */
public class XmlQuoteDao {
    private static final ReentrantReadWriteLock STORE_LOCK = new ReentrantReadWriteLock(true);
    private final XmlFileSupport xml;
    private final Path quotesPath;

    public XmlQuoteDao(ServletContext context) throws Exception {
        xml = new XmlFileSupport(context);
        quotesPath = xml.configuredPath(context, "quotesXmlPath");
    }

    public Quote create(Quote quote) throws Exception {
        STORE_LOCK.writeLock().lock();
        try {
            Document document = xml.parseValidated(quotesPath);
            quote.setId(nextId(document));
            if (quote.getCreatedDate() == null || quote.getCreatedDate().isEmpty()) {
                quote.setCreatedDate(OffsetDateTime.now().toString());
            }
            document.getDocumentElement().appendChild(toElement(document, quote));
            xml.write(document, quotesPath);
            return quote;
        } finally {
            STORE_LOCK.writeLock().unlock();
        }
    }

    public List<Quote> findAllForUser(String username) throws Exception {
        STORE_LOCK.readLock().lock();
        try {
            Document document = xml.parseValidated(quotesPath);
            List<Quote> results = new ArrayList<>();
            NodeList nodes = document.getElementsByTagNameNS(XmlFileSupport.NS, "quote");
            for (int i = 0; i < nodes.getLength(); i++) {
                Element element = (Element) nodes.item(i);
                if (username.equals(element.getAttribute("username"))) {
                    results.add(fromElement(element));
                }
            }
            return results;
        } finally {
            STORE_LOCK.readLock().unlock();
        }
    }

    public Optional<Quote> findById(String id) throws Exception {
        STORE_LOCK.readLock().lock();
        try {
            return findById(xml.parseValidated(quotesPath), id);
        } finally {
            STORE_LOCK.readLock().unlock();
        }
    }

    public boolean update(Quote quote) throws Exception {
        STORE_LOCK.writeLock().lock();
        try {
            Document document = xml.parseValidated(quotesPath);
            Optional<Quote> current = findById(document, quote.getId());
            if (!current.isPresent()) return false;
            if (quote.getCreatedDate() == null || quote.getCreatedDate().isEmpty()) {
                quote.setCreatedDate(current.get().getCreatedDate());
            }
            Element existing = findElement(document, quote.getId());
            existing.getParentNode().replaceChild(toElement(document, quote), existing);
            xml.write(document, quotesPath);
            return true;
        } finally {
            STORE_LOCK.writeLock().unlock();
        }
    }

    public boolean delete(String id) throws Exception {
        STORE_LOCK.writeLock().lock();
        try {
            Document document = xml.parseValidated(quotesPath);
            Element existing = findElement(document, id);
            if (existing == null) return false;
            existing.getParentNode().removeChild(existing);
            xml.write(document, quotesPath);
            return true;
        } finally {
            STORE_LOCK.writeLock().unlock();
        }
    }

    /** Supplies a detached, user-scoped XML document to the XSLT controller. */
    public Document documentForUser(String username) throws Exception {
        STORE_LOCK.readLock().lock();
        try {
            Document stored = xml.parseValidated(quotesPath);
            Document scoped = xml.newDocument();
            Element root = scoped.createElementNS(XmlFileSupport.NS, "ts:quotes");
            root.setAttributeNS("http://www.w3.org/2000/xmlns/", "xmlns:ts", XmlFileSupport.NS);
            scoped.appendChild(root);
            NodeList nodes = stored.getElementsByTagNameNS(XmlFileSupport.NS, "quote");
            for (int i = 0; i < nodes.getLength(); i++) {
                Element element = (Element) nodes.item(i);
                if (username.equals(element.getAttribute("username"))) {
                    Node imported = scoped.importNode(element, true);
                    root.appendChild(imported);
                }
            }
            return scoped;
        } finally {
            STORE_LOCK.readLock().unlock();
        }
    }

    public Path getQuotesPath() { return quotesPath; }

    private Optional<Quote> findById(Document document, String id) {
        Element element = findElement(document, id);
        return element == null ? Optional.empty() : Optional.of(fromElement(element));
    }

    private Element findElement(Document document, String id) {
        NodeList nodes = document.getElementsByTagNameNS(XmlFileSupport.NS, "quote");
        for (int i = 0; i < nodes.getLength(); i++) {
            Element element = (Element) nodes.item(i);
            if (id.equals(element.getAttribute("id"))) return element;
        }
        return null;
    }

    private String nextId(Document document) {
        int greatest = 0;
        NodeList nodes = document.getElementsByTagNameNS(XmlFileSupport.NS, "quote");
        for (int i = 0; i < nodes.getLength(); i++) {
            String id = ((Element) nodes.item(i)).getAttribute("id");
            if (id.matches("Q\\d+")) greatest = Math.max(greatest, Integer.parseInt(id.substring(1)));
        }
        return "Q" + (greatest + 1);
    }

    private Element toElement(Document document, Quote quote) {
        Element element = document.createElementNS(XmlFileSupport.NS, "ts:quote");
        element.setAttribute("id", quote.getId());
        element.setAttribute("username", quote.getUsername());
        element.setAttribute("rateRef", quote.getRateId());
        append(document, element, "age", Integer.toString(quote.getAge()));
        append(document, element, "gender", quote.getGender());
        append(document, element, "tobaccoUse", quote.getTobaccoUse());
        append(document, element, "coverageAmount", Double.toString(quote.getCoverageAmount()));
        append(document, element, "termYears", Integer.toString(quote.getTermYears()));
        append(document, element, "monthlyPremium", Double.toString(quote.getMonthlyPremium()));
        append(document, element, "annualPremium", Double.toString(quote.getAnnualPremium()));
        append(document, element, "totalTermCost", Double.toString(quote.getTotalTermCost()));
        append(document, element, "createdDate", quote.getCreatedDate());
        return element;
    }

    private void append(Document document, Element parent, String name, String text) {
        Element child = document.createElementNS(XmlFileSupport.NS, "ts:" + name);
        child.setTextContent(text);
        parent.appendChild(child);
    }

    private Quote fromElement(Element element) {
        Quote quote = new Quote();
        quote.setId(element.getAttribute("id"));
        quote.setUsername(element.getAttribute("username"));
        quote.setRateId(element.getAttribute("rateRef"));
        quote.setAge(Integer.parseInt(text(element, "age")));
        quote.setGender(text(element, "gender"));
        quote.setTobaccoUse(text(element, "tobaccoUse"));
        quote.setCoverageAmount(Double.parseDouble(text(element, "coverageAmount")));
        quote.setTermYears(Integer.parseInt(text(element, "termYears")));
        quote.setMonthlyPremium(Double.parseDouble(text(element, "monthlyPremium")));
        quote.setAnnualPremium(Double.parseDouble(text(element, "annualPremium")));
        quote.setTotalTermCost(Double.parseDouble(text(element, "totalTermCost")));
        quote.setCreatedDate(text(element, "createdDate"));
        return quote;
    }

    private String text(Element parent, String localName) {
        return parent.getElementsByTagNameNS(XmlFileSupport.NS, localName).item(0).getTextContent();
    }
}
