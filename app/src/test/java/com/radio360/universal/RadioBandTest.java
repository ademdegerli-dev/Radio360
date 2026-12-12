package com.radio360.universal;
import org.junit.Test;
import static org.junit.Assert.*;
public class RadioBandTest {
 @Test public void fmBounds(){assertEquals(87500,RadioBand.FM.normalize(1));assertEquals(108000,RadioBand.FM.normalize(999999));assertEquals(87500,RadioBand.FM.next(108000,1));assertEquals(108000,RadioBand.FM.next(87500,-1));}
 @Test public void amGrid(){assertEquals(540,RadioBand.AM.next(531,1));assertEquals(531,RadioBand.AM.next(1602,1));assertEquals(531,RadioBand.AM.normalize(535));}
 @Test public void dabChannels(){assertEquals(38,RadioBand.CHANNELS.length);assertEquals(38,RadioBand.DAB_KHZ.length);assertEquals(0,RadioBand.DAB_PLUS.next(37,1));assertTrue(RadioBand.DAB.format(37).contains("13F"));}
}
