package com.termshield.dao;

import com.termshield.model.Rate;
import jakarta.servlet.ServletContext;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import java.nio.file.Path;
import java.util.Optional;

/** Read-only, XSD-validated repository of the actuarial tables. */
public class XmlRateDao {
    private final XmlFileSupport xml;
    private final Path ratesPath;

    public XmlRateDao(ServletContext context) throws Exception {
        xml = new XmlFileSupport(context);
        ratesPath = xml.configuredPath(context, "ratesXmlPath");
    }

    public Optional<Rate> findRate(int age, String gender, String tobaccoUse, int termYears) throws Exception {
        String bracket = ageBracketFor(age);
        if (bracket == null) {
            return Optional.empty();
        }
        xml.validateDtd(ratesPath);
        Document document = xml.parseValidated(ratesPath);
        NodeList rates = document.getElementsByTagNameNS(XmlFileSupport.NS, "rate");
        for (int i = 0; i < rates.getLength(); i++) {
            Element rate = (Element) rates.item(i);
            if (bracket.equals(rate.getAttribute("ageBracket"))
                    && gender.equals(rate.getAttribute("gender"))
                    && tobaccoUse.equals(rate.getAttribute("tobaccoUse"))
                    && termYears == Integer.parseInt(rate.getAttribute("termYears"))) {
                return Optional.of(toRate(rate));
            }
        }
        return Optional.empty();
    }

    public Optional<Rate> findById(String id) throws Exception {
        xml.validateDtd(ratesPath);
        Document document = xml.parseValidated(ratesPath);
        NodeList rates = document.getElementsByTagNameNS(XmlFileSupport.NS, "rate");
        for (int i = 0; i < rates.getLength(); i++) {
            Element rate = (Element) rates.item(i);
            if (id.equals(rate.getAttribute("id"))) {
                return Optional.of(toRate(rate));
            }
        }
        return Optional.empty();
    }

    public Path getRatesPath() { return ratesPath; }

    private Rate toRate(Element rate) {
        return new Rate(rate.getAttribute("id"), rate.getAttribute("ageBracket"),
                rate.getAttribute("gender"), rate.getAttribute("tobaccoUse"),
                Integer.parseInt(rate.getAttribute("termYears")), Double.parseDouble(rate.getAttribute("baseRate")));
    }

    private String ageBracketFor(int age) {
        if (age >= 18 && age <= 29) return "18-29";
        if (age <= 39) return "30-39";
        if (age <= 49) return "40-49";
        if (age <= 59) return "50-59";
        if (age <= 65) return "60-65";
        return null;
    }
}
