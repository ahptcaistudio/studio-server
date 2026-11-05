package com.ruoyi.system.service.support;

import java.io.InputStream;
import java.util.Locale;
import java.util.Set;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.w3c.dom.NamedNodeMap;

/** Only passive vector artwork may be published as a studio icon. */
public final class StudioSvgValidator
{
    private static final Set<String> ELEMENTS = Set.of("svg", "g", "defs", "path", "rect",
            "circle", "ellipse", "line", "polyline", "polygon", "text", "tspan", "title",
            "desc", "linearGradient", "radialGradient", "stop", "clipPath", "mask", "use",
            "symbol", "pattern", "metadata");

    private StudioSvgValidator() { }

    public static void validate(InputStream input) throws Exception
    {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        factory.setXIncludeAware(false);
        factory.setExpandEntityReferences(false);
        Element root = factory.newDocumentBuilder().parse(input).getDocumentElement();
        if (!"svg".equals(root.getLocalName())) reject();
        NodeList elements = root.getOwnerDocument().getElementsByTagName("*");
        for (int i = 0; i < elements.getLength(); i++)
        {
            Element element = (Element) elements.item(i);
            if (!ELEMENTS.contains(element.getLocalName())
                    || !"http://www.w3.org/2000/svg".equals(element.getNamespaceURI())) reject();
            NamedNodeMap attrs = element.getAttributes();
            for (int j = 0; j < attrs.getLength(); j++)
            {
                String name = attrs.item(j).getLocalName().toLowerCase(Locale.ROOT);
                String value = attrs.item(j).getNodeValue().trim().toLowerCase(Locale.ROOT);
                if (name.startsWith("on") || name.equals("style") || name.equals("base")) reject();
                if (name.equals("href") && !value.startsWith("#")) reject();
                if (value.contains("url") && !value.matches("url\\(\\s*#[a-z0-9_-]+\\s*\\)")) reject();
            }
        }
        // Processing instructions can reference external stylesheets.
        for (org.w3c.dom.Node node = root.getOwnerDocument().getFirstChild(); node != null; node = node.getNextSibling())
            if (node.getNodeType() == org.w3c.dom.Node.PROCESSING_INSTRUCTION_NODE) reject();
    }

    private static void reject()
    {
        throw new com.ruoyi.common.exception.ServiceException("请上传纯矢量 SVG 图标，不支持脚本、样式标签或外部资源");
    }
}
