package liamTest;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.CompositeByteBuf;
import io.netty.buffer.Unpooled;
import org.junit.Test;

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
}
