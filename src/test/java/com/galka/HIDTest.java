package com.galka;

import com.galka.hid.*;
import com.galka.service.ScannedListener;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.FieldSource;

import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class HIDTest {
    //    public static final String input = "0123456789\n" +
//            "ABCDEFGHIJKLMNOPQRSTUVWXYZ\n" +
//            "abcdefghijklmnopqrstuvwxyz\n" +
//            "-_=+[{]}\\|;:'\",<.>/?`~!@#$%^&*()\n" +
//            "Pracownik1\n" +
//            "MACIEK\n" +
//            "SKRECANIE\n" +
//            "ROZKLADANIE TOWARU\n" +
//            "WYJAZD DO HURTOWNI\n";
    public static final Gson GSON = new Gson();
    private HID hid = new HID(new FakeEventPublisher(null), "", "");


    public static final List<String> DATA_0123456789 = List.of("[{\"in\":{\"rawCode\":48,\"keyCode\":11,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282033953,\"modifiers\":0,\"reserved\":0},\"out\":\"0\"},\n" +
            "{\"in\":{\"rawCode\":49,\"keyCode\":2,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282033953,\"modifiers\":0,\"reserved\":0},\"out\":\"1\"},\n" +
            "{\"in\":{\"rawCode\":50,\"keyCode\":3,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282033968,\"modifiers\":0,\"reserved\":0},\"out\":\"2\"},\n" +
            "{\"in\":{\"rawCode\":51,\"keyCode\":4,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282033968,\"modifiers\":0,\"reserved\":0},\"out\":\"3\"},\n" +
            "{\"in\":{\"rawCode\":52,\"keyCode\":5,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282033968,\"modifiers\":0,\"reserved\":0},\"out\":\"4\"},\n" +
            "{\"in\":{\"rawCode\":53,\"keyCode\":6,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282033968,\"modifiers\":0,\"reserved\":0},\"out\":\"5\"},\n" +
            "{\"in\":{\"rawCode\":54,\"keyCode\":7,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282033968,\"modifiers\":0,\"reserved\":0},\"out\":\"6\"},\n" +
            "{\"in\":{\"rawCode\":55,\"keyCode\":8,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282033968,\"modifiers\":0,\"reserved\":0},\"out\":\"7\"},\n" +
            "{\"in\":{\"rawCode\":56,\"keyCode\":9,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282033968,\"modifiers\":0,\"reserved\":0},\"out\":\"8\"},\n" +
            "{\"in\":{\"rawCode\":57,\"keyCode\":10,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282033968,\"modifiers\":0,\"reserved\":0},\"out\":\"9\"},\n" +
            "{\"in\":{\"rawCode\":13,\"keyCode\":28,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282033984,\"modifiers\":0,\"reserved\":0},\"out\":\"Enter\"}" +
            "]"
    );

    //0123456789\n
    @ParameterizedTest
    @FieldSource("DATA_0123456789")
    void test_0123456789(String input) {
        //given
        final List<TestEvent> testEvents = (List<TestEvent>) GSON.fromJson(input, TypeToken.getParameterized(List.class, TestEvent.class));
        final String expected = buildExpected(testEvents);

        Mapped result = null;

        //when
        for (TestEvent e : testEvents) {
            result = hid.mapNativeKeyEvent(e.getIn());
        }

        //then
        assertNotNull(result);
        assertEquals(Status.TEXT_MAPPING_FINISHED, result.getStatus());
        assertEquals(expected, result.getResult());
        assertEquals(0, result.getNativeEvents().size());
    }

    private String buildExpected(final List<TestEvent> testEvents) {
        final String expected = testEvents.stream()
                .filter(testEvent -> testEvent.getIn().getKeyLocation() == 1)
                .map(TestEvent::getOut)
                .collect(Collectors.joining());
        return expected.substring(0, expected.length() - "Enter".length());
    }

    public static final List<String> DATA_abcdefghijklmnopqrstuvwxyz = List.of("[{\"in\":{\"rawCode\":65,\"keyCode\":30,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282235890,\"modifiers\":0,\"reserved\":0},\"out\":\"a\"},\n" +
            "  {\"in\":{\"rawCode\":66,\"keyCode\":48,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282235890,\"modifiers\":0,\"reserved\":0},\"out\":\"b\"},\n" +
            "  {\"in\":{\"rawCode\":67,\"keyCode\":46,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282235890,\"modifiers\":0,\"reserved\":0},\"out\":\"c\"},\n" +
            "  {\"in\":{\"rawCode\":68,\"keyCode\":32,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282235906,\"modifiers\":0,\"reserved\":0},\"out\":\"d\"},\n" +
            "  {\"in\":{\"rawCode\":69,\"keyCode\":18,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282235906,\"modifiers\":0,\"reserved\":0},\"out\":\"e\"},\n" +
            "  {\"in\":{\"rawCode\":70,\"keyCode\":33,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282235906,\"modifiers\":0,\"reserved\":0},\"out\":\"f\"},\n" +
            "  {\"in\":{\"rawCode\":71,\"keyCode\":34,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282235906,\"modifiers\":0,\"reserved\":0},\"out\":\"g\"},\n" +
            "  {\"in\":{\"rawCode\":72,\"keyCode\":35,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282235906,\"modifiers\":0,\"reserved\":0},\"out\":\"h\"},\n" +
            "  {\"in\":{\"rawCode\":73,\"keyCode\":23,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282235906,\"modifiers\":0,\"reserved\":0},\"out\":\"i\"},\n" +
            "  {\"in\":{\"rawCode\":74,\"keyCode\":36,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282235921,\"modifiers\":0,\"reserved\":0},\"out\":\"j\"},\n" +
            "  {\"in\":{\"rawCode\":75,\"keyCode\":37,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282235921,\"modifiers\":0,\"reserved\":0},\"out\":\"k\"},\n" +
            "  {\"in\":{\"rawCode\":76,\"keyCode\":38,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282235921,\"modifiers\":0,\"reserved\":0},\"out\":\"l\"},\n" +
            "  {\"in\":{\"rawCode\":77,\"keyCode\":50,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282235921,\"modifiers\":0,\"reserved\":0},\"out\":\"m\"},\n" +
            "  {\"in\":{\"rawCode\":78,\"keyCode\":49,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282235921,\"modifiers\":0,\"reserved\":0},\"out\":\"n\"},\n" +
            "  {\"in\":{\"rawCode\":79,\"keyCode\":24,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282235921,\"modifiers\":0,\"reserved\":0},\"out\":\"o\"},\n" +
            "  {\"in\":{\"rawCode\":80,\"keyCode\":25,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282235937,\"modifiers\":0,\"reserved\":0},\"out\":\"p\"},\n" +
            "  {\"in\":{\"rawCode\":81,\"keyCode\":16,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282235937,\"modifiers\":0,\"reserved\":0},\"out\":\"q\"},\n" +
            "  {\"in\":{\"rawCode\":82,\"keyCode\":19,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282235937,\"modifiers\":0,\"reserved\":0},\"out\":\"r\"},\n" +
            "  {\"in\":{\"rawCode\":83,\"keyCode\":31,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282235937,\"modifiers\":0,\"reserved\":0},\"out\":\"s\"},\n" +
            "  {\"in\":{\"rawCode\":84,\"keyCode\":20,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282235937,\"modifiers\":0,\"reserved\":0},\"out\":\"t\"},\n" +
            "  {\"in\":{\"rawCode\":85,\"keyCode\":22,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282235937,\"modifiers\":0,\"reserved\":0},\"out\":\"u\"},\n" +
            "  {\"in\":{\"rawCode\":86,\"keyCode\":47,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282235937,\"modifiers\":0,\"reserved\":0},\"out\":\"v\"},\n" +
            "  {\"in\":{\"rawCode\":87,\"keyCode\":17,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282235937,\"modifiers\":0,\"reserved\":0},\"out\":\"w\"},\n" +
            "  {\"in\":{\"rawCode\":88,\"keyCode\":45,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282235953,\"modifiers\":0,\"reserved\":0},\"out\":\"x\"},\n" +
            "  {\"in\":{\"rawCode\":89,\"keyCode\":21,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282235953,\"modifiers\":0,\"reserved\":0},\"out\":\"y\"},\n" +
            "  {\"in\":{\"rawCode\":90,\"keyCode\":44,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282235953,\"modifiers\":0,\"reserved\":0},\"out\":\"z\"},\n" +
            "  {\"in\":{\"rawCode\":13,\"keyCode\":28,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282235953,\"modifiers\":0,\"reserved\":0},\"out\":\"Enter\"}]"
    );

//        for (final Event event : events) {
//            System.out.println(event);
//        }
//        final long noOfEvents = events.stream().filter(e -> e.getIn().getModifiers() == 0).count();

    //abcdefghijklmnopqrstuvwxyz\n
    @ParameterizedTest
    @FieldSource("DATA_abcdefghijklmnopqrstuvwxyz")
    void test_abcdefghijklmnopqrstuvwxyz(String input) {
        //given
        final List<TestEvent> testEvents = (List<TestEvent>) GSON.fromJson(input, TypeToken.getParameterized(List.class, TestEvent.class));
        final String expected = buildExpected(testEvents);
        Mapped result = null;

        //when
        for (TestEvent e : testEvents) {
            result = hid.mapNativeKeyEvent(e.getIn());
        }

        //then
        assertNotNull(result);
        assertEquals(Status.TEXT_MAPPING_FINISHED, result.getStatus());
        assertEquals(expected, result.getResult());
        assertEquals(0, result.getNativeEvents().size());
    }

    public static final List<String> DATA_ABCDEFGHIJKLMNOPQRSTUVWXYZ = List.of("[{\"in\":{\"rawCode\":160,\"keyCode\":42,\"keyChar\":\"\uFFFF\",\"keyLocation\":2,\"id\":2401,\"when\":282155015,\"modifiers\":1,\"reserved\":0},\"out\":\"Left Shift\"},\n" +
            " {\"in\":{\"rawCode\":65,\"keyCode\":30,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282155015,\"modifiers\":1,\"reserved\":0},\"out\":\"A\"},\n" +
            " {\"in\":{\"rawCode\":160,\"keyCode\":42,\"keyChar\":\"\uFFFF\",\"keyLocation\":2,\"id\":2401,\"when\":282155031,\"modifiers\":1,\"reserved\":0},\"out\":\"Left Shift\"},\n" +
            " {\"in\":{\"rawCode\":66,\"keyCode\":48,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282155031,\"modifiers\":1,\"reserved\":0},\"out\":\"B\"},\n" +
            " {\"in\":{\"rawCode\":160,\"keyCode\":42,\"keyChar\":\"\uFFFF\",\"keyLocation\":2,\"id\":2401,\"when\":282155031,\"modifiers\":1,\"reserved\":0},\"out\":\"Left Shift\"},\n" +
            " {\"in\":{\"rawCode\":67,\"keyCode\":46,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282155031,\"modifiers\":1,\"reserved\":0},\"out\":\"C\"},\n" +
            " {\"in\":{\"rawCode\":160,\"keyCode\":42,\"keyChar\":\"\uFFFF\",\"keyLocation\":2,\"id\":2401,\"when\":282155031,\"modifiers\":1,\"reserved\":0},\"out\":\"Left Shift\"},\n" +
            " {\"in\":{\"rawCode\":68,\"keyCode\":32,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282155031,\"modifiers\":1,\"reserved\":0},\"out\":\"D\"},\n" +
            " {\"in\":{\"rawCode\":160,\"keyCode\":42,\"keyChar\":\"\uFFFF\",\"keyLocation\":2,\"id\":2401,\"when\":282155031,\"modifiers\":1,\"reserved\":0},\"out\":\"Left Shift\"},\n" +
            " {\"in\":{\"rawCode\":69,\"keyCode\":18,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282155031,\"modifiers\":1,\"reserved\":0},\"out\":\"E\"},\n" +
            " {\"in\":{\"rawCode\":160,\"keyCode\":42,\"keyChar\":\"\uFFFF\",\"keyLocation\":2,\"id\":2401,\"when\":282155046,\"modifiers\":1,\"reserved\":0},\"out\":\"Left Shift\"},\n" +
            " {\"in\":{\"rawCode\":70,\"keyCode\":33,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282155046,\"modifiers\":1,\"reserved\":0},\"out\":\"F\"},\n" +
            " {\"in\":{\"rawCode\":160,\"keyCode\":42,\"keyChar\":\"\uFFFF\",\"keyLocation\":2,\"id\":2401,\"when\":282155046,\"modifiers\":1,\"reserved\":0},\"out\":\"Left Shift\"},\n" +
            " {\"in\":{\"rawCode\":71,\"keyCode\":34,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282155046,\"modifiers\":1,\"reserved\":0},\"out\":\"G\"},\n" +
            " {\"in\":{\"rawCode\":160,\"keyCode\":42,\"keyChar\":\"\uFFFF\",\"keyLocation\":2,\"id\":2401,\"when\":282155046,\"modifiers\":1,\"reserved\":0},\"out\":\"Left Shift\"},\n" +
            " {\"in\":{\"rawCode\":72,\"keyCode\":35,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282155046,\"modifiers\":1,\"reserved\":0},\"out\":\"H\"},\n" +
            " {\"in\":{\"rawCode\":160,\"keyCode\":42,\"keyChar\":\"\uFFFF\",\"keyLocation\":2,\"id\":2401,\"when\":282155046,\"modifiers\":1,\"reserved\":0},\"out\":\"Left Shift\"},\n" +
            " {\"in\":{\"rawCode\":73,\"keyCode\":23,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282155046,\"modifiers\":1,\"reserved\":0},\"out\":\"I\"},\n" +
            " {\"in\":{\"rawCode\":160,\"keyCode\":42,\"keyChar\":\"\uFFFF\",\"keyLocation\":2,\"id\":2401,\"when\":282155046,\"modifiers\":1,\"reserved\":0},\"out\":\"Left Shift\"},\n" +
            " {\"in\":{\"rawCode\":74,\"keyCode\":36,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282155046,\"modifiers\":1,\"reserved\":0},\"out\":\"J\"},\n" +
            " {\"in\":{\"rawCode\":160,\"keyCode\":42,\"keyChar\":\"\uFFFF\",\"keyLocation\":2,\"id\":2401,\"when\":282155062,\"modifiers\":1,\"reserved\":0},\"out\":\"Left Shift\"},\n" +
            " {\"in\":{\"rawCode\":75,\"keyCode\":37,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282155062,\"modifiers\":1,\"reserved\":0},\"out\":\"K\"},\n" +
            " {\"in\":{\"rawCode\":160,\"keyCode\":42,\"keyChar\":\"\uFFFF\",\"keyLocation\":2,\"id\":2401,\"when\":282155062,\"modifiers\":1,\"reserved\":0},\"out\":\"Left Shift\"},\n" +
            " {\"in\":{\"rawCode\":76,\"keyCode\":38,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282155062,\"modifiers\":1,\"reserved\":0},\"out\":\"L\"},\n" +
            " {\"in\":{\"rawCode\":160,\"keyCode\":42,\"keyChar\":\"\uFFFF\",\"keyLocation\":2,\"id\":2401,\"when\":282155062,\"modifiers\":1,\"reserved\":0},\"out\":\"Left Shift\"},\n" +
            " {\"in\":{\"rawCode\":77,\"keyCode\":50,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282155062,\"modifiers\":1,\"reserved\":0},\"out\":\"M\"},\n" +
            " {\"in\":{\"rawCode\":160,\"keyCode\":42,\"keyChar\":\"\uFFFF\",\"keyLocation\":2,\"id\":2401,\"when\":282155062,\"modifiers\":1,\"reserved\":0},\"out\":\"Left Shift\"},\n" +
            " {\"in\":{\"rawCode\":78,\"keyCode\":49,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282155062,\"modifiers\":1,\"reserved\":0},\"out\":\"N\"},\n" +
            " {\"in\":{\"rawCode\":160,\"keyCode\":42,\"keyChar\":\"\uFFFF\",\"keyLocation\":2,\"id\":2401,\"when\":282155062,\"modifiers\":1,\"reserved\":0},\"out\":\"Left Shift\"},\n" +
            " {\"in\":{\"rawCode\":160,\"keyCode\":42,\"keyChar\":\"\uFFFF\",\"keyLocation\":2,\"id\":2401,\"when\":282155078,\"modifiers\":1,\"reserved\":0},\"out\":\"Left Shift\"},\n" +
            " {\"in\":{\"rawCode\":80,\"keyCode\":25,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282155078,\"modifiers\":1,\"reserved\":0},\"out\":\"P\"},\n" +
            " {\"in\":{\"rawCode\":160,\"keyCode\":42,\"keyChar\":\"\uFFFF\",\"keyLocation\":2,\"id\":2401,\"when\":282155078,\"modifiers\":1,\"reserved\":0},\"out\":\"Left Shift\"},\n" +
            " {\"in\":{\"rawCode\":81,\"keyCode\":16,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282155078,\"modifiers\":1,\"reserved\":0},\"out\":\"Q\"},\n" +
            " {\"in\":{\"rawCode\":160,\"keyCode\":42,\"keyChar\":\"\uFFFF\",\"keyLocation\":2,\"id\":2401,\"when\":282155078,\"modifiers\":1,\"reserved\":0},\"out\":\"Left Shift\"},\n" +
            " {\"in\":{\"rawCode\":82,\"keyCode\":19,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282155078,\"modifiers\":1,\"reserved\":0},\"out\":\"R\"},\n" +
            " {\"in\":{\"rawCode\":160,\"keyCode\":42,\"keyChar\":\"\uFFFF\",\"keyLocation\":2,\"id\":2401,\"when\":282155078,\"modifiers\":1,\"reserved\":0},\"out\":\"Left Shift\"},\n" +
            " {\"in\":{\"rawCode\":160,\"keyCode\":42,\"keyChar\":\"\uFFFF\",\"keyLocation\":2,\"id\":2401,\"when\":282155078,\"modifiers\":1,\"reserved\":0},\"out\":\"Left Shift\"},\n" +
            " {\"in\":{\"rawCode\":84,\"keyCode\":20,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282155078,\"modifiers\":1,\"reserved\":0},\"out\":\"T\"},\n" +
            " {\"in\":{\"rawCode\":160,\"keyCode\":42,\"keyChar\":\"\uFFFF\",\"keyLocation\":2,\"id\":2401,\"when\":282155078,\"modifiers\":1,\"reserved\":0},\"out\":\"Left Shift\"},\n" +
            " {\"in\":{\"rawCode\":85,\"keyCode\":22,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282155078,\"modifiers\":1,\"reserved\":0},\"out\":\"U\"},\n" +
            " {\"in\":{\"rawCode\":160,\"keyCode\":42,\"keyChar\":\"\uFFFF\",\"keyLocation\":2,\"id\":2401,\"when\":282155078,\"modifiers\":1,\"reserved\":0},\"out\":\"Left Shift\"},\n" +
            " {\"in\":{\"rawCode\":86,\"keyCode\":47,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282155078,\"modifiers\":1,\"reserved\":0},\"out\":\"V\"},\n" +
            " {\"in\":{\"rawCode\":160,\"keyCode\":42,\"keyChar\":\"\uFFFF\",\"keyLocation\":2,\"id\":2401,\"when\":282155078,\"modifiers\":1,\"reserved\":0},\"out\":\"Left Shift\"},\n" +
            " {\"in\":{\"rawCode\":87,\"keyCode\":17,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282155078,\"modifiers\":1,\"reserved\":0},\"out\":\"W\"},\n" +
            " {\"in\":{\"rawCode\":160,\"keyCode\":42,\"keyChar\":\"\uFFFF\",\"keyLocation\":2,\"id\":2401,\"when\":282155093,\"modifiers\":1,\"reserved\":0},\"out\":\"Left Shift\"},\n" +
            " {\"in\":{\"rawCode\":88,\"keyCode\":45,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282155093,\"modifiers\":1,\"reserved\":0},\"out\":\"X\"},\n" +
            " {\"in\":{\"rawCode\":160,\"keyCode\":42,\"keyChar\":\"\uFFFF\",\"keyLocation\":2,\"id\":2401,\"when\":282155093,\"modifiers\":1,\"reserved\":0},\"out\":\"Left Shift\"},\n" +
            " {\"in\":{\"rawCode\":89,\"keyCode\":21,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282155093,\"modifiers\":1,\"reserved\":0},\"out\":\"Y\"},\n" +
            " {\"in\":{\"rawCode\":160,\"keyCode\":42,\"keyChar\":\"\uFFFF\",\"keyLocation\":2,\"id\":2401,\"when\":282155093,\"modifiers\":1,\"reserved\":0},\"out\":\"Left Shift\"},\n" +
            " {\"in\":{\"rawCode\":90,\"keyCode\":44,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282155093,\"modifiers\":1,\"reserved\":0},\"out\":\"Z\"}," +
            " {\"in\":{\"rawCode\":13,\"keyCode\":28,\"keyChar\":\"\uFFFF\",\"keyLocation\":1,\"id\":2401,\"when\":282235953,\"modifiers\":0,\"reserved\":0},\"out\":\"Enter\"}]"
    );

//        for (final Event event : events) {
//            System.out.println(event);
//        }
//        final long noOfEvents = events.stream().filter(e -> e.getIn().getModifiers() == 0).count();

    //ABCDEFGHIJKLMNOPQRSTUVWXYZ\n
    @ParameterizedTest
    @FieldSource("DATA_ABCDEFGHIJKLMNOPQRSTUVWXYZ")
    void test_ABCDEFGHIJKLMNOPQRSTUVWXYZ(String input) {
        //given
        final List<TestEvent> testEvents = (List<TestEvent>) GSON.fromJson(input, TypeToken.getParameterized(List.class, TestEvent.class));
        final String expected = buildExpected(testEvents);
        Mapped result = null;

        //when
        for (TestEvent e : testEvents) {
            result = hid.mapNativeKeyEvent(e.getIn());
        }

        //then
        assertNotNull(result);
        assertEquals(Status.TEXT_MAPPING_FINISHED, result.getStatus());
        assertEquals(expected, result.getResult());
        assertEquals(0, result.getNativeEvents().size());
    }
}

