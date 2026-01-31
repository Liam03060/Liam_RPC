package liamTest;

import com.Liam.netty.AppClient;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.CompositeByteBuf;
import io.netty.buffer.Unpooled;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

public class nettyTest {

    @Test
    public void TestByteBuf(){
        ByteBuf header = Unpooled.buffer();
        ByteBuf body = Unpooled.buffer();
        CompositeByteBuf byteBuf = Unpooled.compositeBuffer();

        byteBuf.addComponents(header,body);

    }

    @Test
    public void wrapper(){
        byte[] buf = new byte[1024];
        byte[] buf1 = new byte[1024];

        ByteBuf byteBuf = Unpooled.wrappedBuffer(buf, buf1);
        System.out.println(byteBuf);
    }

    @Test
    public void testMessage() throws IOException {
        ByteBuf message = Unpooled.buffer();
        message.writeBytes("Liam".getBytes(StandardCharsets.UTF_8));
        message.writeByte('1');
        message.writeShort(125);
        message.writeInt(256);
        message.writeLong(12345L);

        AppClient appClient = new AppClient(1,"0101");
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        ObjectOutputStream oos = new ObjectOutputStream(outputStream);
        oos.writeObject(appClient);

        byte[] byteArray = outputStream.toByteArray();
        message.writeBytes(byteArray);

        printAsBinary(message);

    }

    public static void printAsBinary(ByteBuf byteBuf) {
        byte[] bytes = new byte[byteBuf.readableBytes()];
        byteBuf.getBytes(byteBuf.readerIndex(), bytes);

        String binaryString = ByteBufUtil.hexDump(bytes);
        StringBuilder formattedBinary = new StringBuilder();

        for (int i = 0; i < binaryString.length(); i += 2) {
            formattedBinary.append(binaryString.substring(i, i + 2)).append(" ");
        }

        System.out.println("Binary representation: " + formattedBinary.toString());
    }

    @Test
    public void TestCompression() throws IOException {
        byte[] buf = new byte[]{12,14,2,5,78,79,36,58,12,14,2,5,78,79,36,58,12,14,2,5,78,79,36,58,12,14,2,5,78,79,36,58,12,14,2,5,78,79,36,58};

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        GZIPOutputStream gzipOutputStream = new GZIPOutputStream(outputStream);

        gzipOutputStream.write(buf);
        gzipOutputStream.finish();

        byte[] byteArray = outputStream.toByteArray();
        System.out.println(Arrays.toString(byteArray));

    }

    @Test
    public void TestDecompression() throws IOException {
        byte[] buf = new byte[]{31, -117, 8, 0, 0, 0, 0, 0, 0, -1, -29, -31, 99, 98, -11, -13, 87, -79, -30, 33, 64, 3, 0, -69, -9, 105, -121, 40, 0, 0, 0};

        ByteArrayInputStream inputStream = new ByteArrayInputStream(buf);
        GZIPInputStream gzipInputStream = new GZIPInputStream(inputStream);

        byte[] bytes = gzipInputStream.readAllBytes();

        System.out.println(Arrays.toString(bytes));
    }
}
