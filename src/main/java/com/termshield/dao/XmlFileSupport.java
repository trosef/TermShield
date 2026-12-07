package com.termshield.dao;

import jakarta.servlet.ServletContext;
import org.w3c.dom.Document;
import org.xml.sax.ErrorHandler;
import org.xml.sax.EntityResolver;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.Files;

/** Namespace-aware JAXP parsing and safe serialization for the XML stores. */
final class XmlFileSupport {
    static final String NS = "http://termshield.example.com/ns/insurance";
    private final Path schemaPath;
    private final Path dtdPath;

    XmlFileSupport(ServletContext context) throws IOException {
        this.schemaPath = resolve(context, "/WEB-INF/data/termshield.xsd");
        this.dtdPath = resolve(context, "/WEB-INF/data/termshield.dtd");
    }

    Path configuredPath(ServletContext context, String parameter) throws IOException {
        String configured = context.getInitParameter(parameter);
        if (configured == null || configured.trim().isEmpty()) {
            throw new IOException("Missing context parameter: " + parameter);
        }
        return resolve(context, configured);
    }

    Path resolve(ServletContext context, String webPath) throws IOException {
        String realPath = context.getRealPath(webPath);
        if (realPath != null) {
            return Paths.get(realPath);
        }
        URL resource = context.getResource(webPath);
        if (resource == null) {
            throw new IOException("Web resource not found: " + webPath);
        }
        try {
            return Paths.get(resource.toURI());
        } catch (URISyntaxException e) {
            throw new IOException("Cannot resolve web resource: " + webPath, e);
        }
    }

    Document parseValidated(Path xmlPath) throws Exception {
        DocumentBuilderFactory factory = baseFactory();
        SchemaFactory schemaFactory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        schemaFactory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        schemaFactory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        Schema schema = schemaFactory.newSchema(schemaPath.toFile());
        factory.setSchema(schema);
        DocumentBuilder builder = factory.newDocumentBuilder();
        builder.setEntityResolver(localDtdOnly());
        builder.setErrorHandler(failingErrors());
        return builder.parse(xmlPath.toFile());
    }

    /** Validates the trusted rates.xml document against the DTD's ID rules. */
    void validateDtd(Path xmlPath) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        factory.setValidating(true);
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setXIncludeAware(false);
        DocumentBuilder builder = factory.newDocumentBuilder();
        builder.setEntityResolver(localDtdOnly());
        builder.setErrorHandler(failingErrors());
        builder.parse(xmlPath.toFile());
    }

    Document parseUnvalidated(Path xmlPath) throws Exception {
        DocumentBuilder builder = baseFactory().newDocumentBuilder();
        builder.setEntityResolver(localDtdOnly());
        builder.setErrorHandler(failingErrors());
        return builder.parse(xmlPath.toFile());
    }

    Document newDocument() throws Exception {
        return baseFactory().newDocumentBuilder().newDocument();
    }

    void write(Document document, Path destination) throws Exception {
        TransformerFactory factory = TransformerFactory.newInstance();
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        Transformer transformer = factory.newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");
        transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
        transformer.transform(new DOMSource(document), new StreamResult(destination.toFile()));
    }

    private DocumentBuilderFactory baseFactory() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setXIncludeAware(false);
        return factory;
    }

    private EntityResolver localDtdOnly() {
        return (publicId, systemId) -> {
            if (systemId == null || systemId.endsWith("termshield.dtd")) {
                InputSource source = new InputSource(Files.newInputStream(dtdPath));
                source.setSystemId(dtdPath.toUri().toString());
                return source;
            }
            throw new SAXException("External XML resource is not permitted: " + systemId);
        };
    }

    private ErrorHandler failingErrors() {
        return new ErrorHandler() {
            @Override public void warning(SAXParseException e) throws SAXException { throw e; }
            @Override public void error(SAXParseException e) throws SAXException { throw e; }
            @Override public void fatalError(SAXParseException e) throws SAXException { throw e; }
        };
    }
}
