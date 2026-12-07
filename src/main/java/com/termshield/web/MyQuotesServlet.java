package com.termshield.web;

import com.termshield.dao.XmlQuoteDao;
import com.termshield.dao.XmlRateDao;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import javax.xml.transform.Source;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.URIResolver;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import java.io.IOException;
import java.net.URL;

/** Produces the authenticated user's XML/XSLT quote-comparison page. */
public class MyQuotesServlet extends HttpServlet {
    private XmlQuoteDao quotes;
    private XmlRateDao rates;

    @Override public void init() throws ServletException {
        try {
            quotes = new XmlQuoteDao(getServletContext());
            rates = new XmlRateDao(getServletContext());
        } catch (Exception e) {
            throw new ServletException("Unable to initialize quote comparison", e);
        }
    }

    @Override protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Object user = request.getSession(false) == null ? null : request.getSession(false).getAttribute("user");
        if (!(user instanceof String)) {
            response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + "/login"));
            return;
        }
        String mode = "tobacco-filter".equals(request.getParameter("filterMode")) ? "tobacco-filter" : "all";
        try {
            URL stylesheet = getServletContext().getResource("/xml/my-quotes.xsl");
            if (stylesheet == null) throw new IOException("Comparison stylesheet is missing.");
            TransformerFactory factory = TransformerFactory.newInstance();
            factory.setURIResolver(localRatesResolver());
            StreamSource xsl = new StreamSource(stylesheet.openStream());
            xsl.setSystemId(stylesheet.toExternalForm());
            Transformer transformer = factory.newTransformer(xsl);
            transformer.setParameter("filterMode", mode);
            transformer.setParameter("quoteUrl", response.encodeURL(request.getContextPath() + "/quote"));
            transformer.setParameter("allUrl", response.encodeURL(request.getContextPath() + "/my-quotes"));
            transformer.setParameter("filterUrl", response.encodeURL(request.getContextPath() + "/my-quotes?filterMode=tobacco-filter"));
            response.setContentType("text/html;charset=UTF-8");
            transformer.transform(new DOMSource(quotes.documentForUser((String) user)), new StreamResult(response.getWriter()));
        } catch (Exception e) {
            throw new ServletException("Unable to transform quote comparison", e);
        }
    }

    private URIResolver localRatesResolver() {
        return new URIResolver() {
            @Override public Source resolve(String href, String base) throws TransformerException {
                if ("rates.xml".equals(href)) {
                    StreamSource source = new StreamSource(rates.getRatesPath().toFile());
                    source.setSystemId(rates.getRatesPath().toUri().toString());
                    return source;
                }
                throw new TransformerException("Only the local rates.xml lookup is permitted.");
            }
        };
    }
}
