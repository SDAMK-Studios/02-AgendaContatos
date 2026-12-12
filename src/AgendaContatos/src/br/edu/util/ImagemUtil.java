package br.edu.util;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;

import javax.imageio.ImageIO;

import javafx.scene.image.Image;

/**
 * Utilitario para recorte central 1:1 e redimensionamento de fotos de perfil
 * para 256x256px (PNG) antes de salvar em MEDIUMBLOB no MySQL.
 */
public final class ImagemUtil {

    public static final int TAMANHO_AVATAR = 256;

    private ImagemUtil() {
    }

    public static byte[] processarArquivoAvatar(File arquivo) throws IOException {
        if (arquivo == null || !arquivo.isFile()) {
            throw new IOException("Arquivo de imagem invalido.");
        }
        BufferedImage original = ImageIO.read(arquivo);
        if (original == null) {
            throw new IOException("Formato nao suportado. Escolha um arquivo PNG ou JPG.");
        }
        int largura = original.getWidth();
        int altura = original.getHeight();
        int lado = Math.min(largura, altura);
        int x = (largura - lado) / 2;
        int y = (altura - lado) / 2;

        BufferedImage recortada = original.getSubimage(x, y, lado, lado);
        BufferedImage redimensionada = new BufferedImage(
                TAMANHO_AVATAR, TAMANHO_AVATAR, BufferedImage.TYPE_INT_ARGB);

        Graphics2D g2d = redimensionada.createGraphics();
        try {
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.drawImage(recortada, 0, 0, TAMANHO_AVATAR, TAMANHO_AVATAR, null);
        } finally {
            g2d.dispose();
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(redimensionada, "png", baos);
        return baos.toByteArray();
    }

    public static Image bytesParaFxImage(byte[] dadosImagem) {
        if (dadosImagem == null || dadosImagem.length == 0) {
            return null;
        }
        try (InputStream is = new ByteArrayInputStream(dadosImagem)) {
            Image img = new Image(is);
            return img.isError() ? null : img;
        } catch (Exception e) {
            return null;
        }
    }
}