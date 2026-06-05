package com.collaborative.whiteboard.service;

import com.collaborative.whiteboard.domain.entity.Board;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Iterator;

/**
 * Server-side export: PDF is a structured summary; PNG draws simple geometry from { elementsJson}.
 * Complex client-side rendering can still use canvas.toDataURL(); this supports archival and sharing.
 */
@Service
@RequiredArgsConstructor
public class BoardExportService {

    private static final int PNG_W = 1200;
    private static final int PNG_H = 800;

    private final ObjectMapper objectMapper;

    public byte[] exportPdf(Board board) throws IOException {
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);
            PDType1Font font = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            float margin = 50;
            float y = page.getMediaBox().getHeight() - margin;
            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                y = drawLine(cs, font, 16, margin, y, "Board: " + safe(board.getTitle()));
                y -= 6;
                y = drawLine(cs, font, 11, margin, y, "Updated: " + board.getUpdatedAt());
                y -= 12;
                if (board.getDescription() != null && !board.getDescription().isBlank()) {
                    y = drawWrapped(cs, font, 10, margin, y, board.getDescription(), 90);
                    y -= 12;
                }
                y = drawWrapped(cs, font, 9, margin, y, "Elements (JSON summary, truncated):", 100);
                y -= 6;
                String json = board.getElementsJson() == null ? "[]" : board.getElementsJson();
                if (json.length() > 8000) {
                    json = json.substring(0, 8000) + " ... (truncated)";
                }
                for (int i = 0; i < json.length(); i += 100) {
                    int end = Math.min(json.length(), i + 100);
                    y = drawLine(cs, font, 7, margin, y, json.substring(i, end));
                }
            }
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            doc.save(baos);
            return baos.toByteArray();
        }
    }

    public byte[] exportPng(Board board) throws IOException {
        BufferedImage img = new BufferedImage(PNG_W, PNG_H, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, PNG_W, PNG_H);
        g.setColor(Color.BLACK);
        g.drawString(safe(board.getTitle()), 20, 30);
        g.setStroke(new BasicStroke(2f));

        JsonNode root = objectMapper.readTree(board.getElementsJson() == null ? "[]" : board.getElementsJson());
        if (root.isArray()) {
            Iterator<JsonNode> it = root.elements();
            int i = 0;
            while (it.hasNext() && i < 500) {
                JsonNode el = it.next();
                renderElement(g, el);
                i++;
            }
        }
        g.dispose();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(img, "png", baos);
        return baos.toByteArray();
    }

    private static void renderElement(Graphics2D g, JsonNode el) {
        String type = el.path("elementType").asText(el.path("type").asText("")).toUpperCase();
        double x = el.path("x").asDouble(Double.NaN);
        double y = el.path("y").asDouble(Double.NaN);
        double w = el.path("w").asDouble(el.path("width").asDouble(Double.NaN));
        double h = el.path("h").asDouble(el.path("height").asDouble(Double.NaN));
        if (Double.isNaN(x) || Double.isNaN(y)) {
            return;
        }
        int xi = (int) (x * PNG_W / 1000.0);
        int yi = (int) (y * PNG_H / 1000.0);
        if (!Double.isNaN(w) && !Double.isNaN(h)) {
            int wi = Math.max(2, (int) (w * PNG_W / 1000.0));
            int hi = Math.max(2, (int) (h * PNG_H / 1000.0));
            g.setColor(new Color(0x333333));
            switch (type) {
                case "CIRCLE", "ELLIPSE" -> g.drawOval(xi, yi, wi, hi);
                case "LINE", "ARROW" -> g.drawLine(xi, yi, xi + wi, yi + hi);
                default -> g.drawRect(xi, yi, wi, hi);
            }
            return;
        }
        g.fillOval(xi - 3, yi - 3, 6, 6);
    }

    private static float drawLine(PDPageContentStream cs, PDType1Font font, float size, float x, float y, String text)
            throws IOException {
        cs.beginText();
        cs.setFont(font, size);
        cs.newLineAtOffset(x, y);
        cs.showText(safePdf(text));
        cs.endText();
        return y - size - 4;
    }

    private static float drawWrapped(PDPageContentStream cs, PDType1Font font, float size, float x, float startY,
                                     String text, int cols) throws IOException {
        float y = startY;
        String[] words = safePdf(text).split("\\s+");
        StringBuilder line = new StringBuilder();
        for (String w : words) {
            if (line.length() + w.length() + 1 > cols) {
                y = drawLine(cs, font, size, x, y, line.toString());
                line = new StringBuilder(w);
            } else {
                if (!line.isEmpty()) {
                    line.append(' ');
                }
                line.append(w);
            }
        }
        if (!line.isEmpty()) {
            y = drawLine(cs, font, size, x, y, line.toString());
        }
        return y;
    }

    private static String safePdf(String s) {
        if (s == null) {
            return "";
        }
        return s.replace('\r', ' ').replace('\n', ' ');
    }

    private static String safe(String s) {
        return s == null ? "" : s;
    }
}
