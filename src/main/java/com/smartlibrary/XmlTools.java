
package com.smartlibrary;

import java.io.File;

import javax.xml.XMLConstants;
import javax.xml.validation.SchemaFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathFactory;

import org.xml.sax.InputSource;

public class XmlTools {

    public static void main(String[] args) throws Exception {

        String folder = "src/main/resources/xml/";

        // Validate XML using XSD
        SchemaFactory factory = SchemaFactory.newInstance(
            XMLConstants.W3C_XML_SCHEMA_NS_URI);

        var schema = factory.newSchema(new File(folder + "catalog.xsd"));
        var validator = schema.newValidator();

        validator.validate(new javax.xml.transform.stream.StreamSource(
            new File(folder + "catalog.xml")));

        System.out.println("XML validation successful!");

        // XPath queries
        XPath xpath = XPathFactory.newInstance().newXPath();

        InputSource source = new InputSource(folder + "catalog.xml");

        String count = xpath.evaluate("count(/catalog/book)", source);
        System.out.println("Number of books: " + count);

        source = new InputSource(folder + "catalog.xml");
        String titles = xpath.evaluate(
            "/catalog/book/title", source);

        System.out.println("First book title: " + titles);

        source = new InputSource(folder + "catalog.xml");
        String available = xpath.evaluate(
            "count(/catalog/book[available='true'])", source);

        System.out.println("Available books: " + available);
    }
}
