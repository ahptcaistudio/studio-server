package com.ruoyi.studio;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import com.ruoyi.system.service.support.StudioSvgValidator;

/** Standalone checks for public icon upload validation. */
public class StudioSvgCheck
{
    private static void validate(String xml) throws Exception
    {
        StudioSvgValidator.validate(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
    }

    public static void main(String[] args) throws Exception
    {
        String start = "<svg xmlns='http://www.w3.org/2000/svg'>";
        validate(start + "<defs><linearGradient id='a'><stop offset='0' stop-color='blue'/></linearGradient></defs><path fill='url(#a)' d='M0 0L10 10'/></svg>");
        for (String content : new String[] {
                "<script>alert(1)</script>", "<path onclick='alert(1)'/>",
                "<use href='https://example.com/icon.svg#a'/>", "<foreignObject/>",
                "<path fill='url(https://example.com/a)'/>", "<style>path{fill:red}</style>",
                "<path style='fill:red'/>" })
        {
            boolean rejected = false;
            try { validate(start + content + "</svg>"); }
            catch (Exception expected) { rejected = true; }
            if (!rejected) throw new AssertionError("Unsafe SVG accepted: " + content);
        }
        boolean rejected = false;
        try { validate("<!DOCTYPE svg [<!ENTITY x SYSTEM 'file:///nonexistent'>]>" + start + "<title>&x;</title></svg>"); }
        catch (Exception expected) { rejected = true; }
        if (!rejected) throw new AssertionError("DTD accepted");
        System.out.println("PASS: vector icon accepted; scripts, external resources, styles and DTD rejected");
    }
}
