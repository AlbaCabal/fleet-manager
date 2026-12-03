package com.company.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class NotificationTest {

    private final int ID = 1;
    private final int ID_INCIDENT = 3;
    private final long ID_EMPLOYEE = 5L;
    private final int RESERVATION_IDTION = 7;
    private final LocalDate DATE = LocalDate.of(2025, 6, 1);
    private final boolean LEIDO = false;
    private final String COMENTARIO = "El vehicle 1234ABC is outOfService.";

    private Notification createNotification() {
        return new Notification(
                ID,
                ID_INCIDENT,
                ID_EMPLOYEE,
                RESERVATION_IDTION,
                DATE,
                LEIDO,
                COMENTARIO
        );
    }

    @Test
    void testCreacionInstance() {
        assertNotNull(createNotification());
    }

    @Test
    void testConstructorAsignaValueesCorrectamente() {

        Notification n = createNotification();

        assertEquals(ID, n.getId());
        assertEquals(ID_INCIDENT, n.getIdIncident());
        assertEquals(ID_EMPLOYEE, n.getEmployeeId());
        assertEquals(RESERVATION_IDTION, n.getReservationId());
        assertEquals(DATE, n.getDate());
        assertEquals(LEIDO, n.isRead());
        assertEquals(COMENTARIO, n.getComment());
    }

    // GETTERS

    @Test
    void testGetId() {
        assertEquals(ID, createNotification().getId());
    }

    @Test
    void testGetIdIncident() {
        assertEquals(ID_INCIDENT, createNotification().getIdIncident());
    }

    @Test
    void testGetEmployeeId() {
        assertEquals(ID_EMPLOYEE, createNotification().getEmployeeId());
    }

    @Test
    void testGetReservationId() {
        assertEquals(RESERVATION_IDTION, createNotification().getReservationId());
    }

    @Test
    void testGetDate() {
        assertEquals(DATE, createNotification().getDate());
    }

    @Test
    void testGetRead() {
        assertFalse(createNotification().isRead());
    }

    @Test
    void testGetComment() {
        assertEquals(COMENTARIO, createNotification().getComment());
    }

    // SETTERS

    @Test
    void testSetId() {
        Notification n = createNotification().setId(99);
        assertEquals(99, n.getId());
    }

    @Test
    void testSetIdIncident() {
        Notification n = createNotification().setIdIncident(10);
        assertEquals(10, n.getIdIncident());
    }

    @Test
    void testSetEmployeeId() {
        Notification n = createNotification().setEmployeeId(20L);
        assertEquals(20L, n.getEmployeeId());
    }

    @Test
    void testSetReservationId() {
        Notification n = createNotification().setReservationId(15);
        assertEquals(15, n.getReservationId());
    }

    @Test
    void testSetDate() {

        LocalDate newDate = LocalDate.of(2025, 7, 1);

        Notification n = createNotification()
                .setDate(newDate);

        assertEquals(newDate, n.getDate());
    }

    @Test
    void testSetRead() {

        Notification n = createNotification()
                .setRead(true);

        assertTrue(n.isRead());
    }

    @Test
    void testSetComment() {

        Notification n = createNotification()
                .setComment("New comment");

        assertEquals(
                "New comment",
                n.getComment()
        );
    }

    // DEVUELVE THIS

    @Test
    void testSetterDevuelveThis() {

        Notification n = createNotification();

        assertSame(
                n,
                n.setComment("other comment")
        );
    }

    // TOSTRING

    @Test
    void testToStringConhasId() {
        assertTrue(
                createNotification()
                        .toString()
                        .contains("id=1")
        );
    }

    @Test
    void testToStringConhasEmployeeId() {
        assertTrue(
                createNotification()
                        .toString()
                        .contains("employeeId=5")
        );
    }

    @Test
    void testToStringConhasComment() {
        assertTrue(
                createNotification()
                        .toString()
                        .contains("outOfService")
        );
    }

    // NULL

    @Test
    void testCommentCanSerNull() {

        Notification n = new Notification(
                ID,
                ID_INCIDENT,
                ID_EMPLOYEE,
                RESERVATION_IDTION,
                DATE,
                LEIDO,
                null
        );

        assertNull(n.getComment());
    }

    // EQUALS

    @Test
    void testEqualsConMismoId() {

        Notification n1 = createNotification();

        Notification n2 = new Notification(
                ID,
                99,
                99L,
                99,
                LocalDate.now(),
                true,
                "other comment"
        );

        assertEquals(n1, n2);
    }

    @Test
    void testEqualsConDistintoId() {

        Notification n1 = createNotification();

        Notification n2 = createNotification()
                .setId(2);

        assertNotEquals(n1, n2);
    }

    @Test
    void testEqualsConNull() {
        assertNotEquals(null, createNotification());
    }

    @Test
    void testEqualsConOtraClase() {
        assertNotEquals("text", createNotification());
    }

    // HASHCODE

    @Test
    void testHashCodeIgualParaMismoId() {

        Notification n1 = createNotification();

        Notification n2 = new Notification(
                ID,
                99,
                99L,
                99,
                LocalDate.now(),
                true,
                "other comment"
        );

        assertEquals(
                n1.hashCode(),
                n2.hashCode()
        );
    }

    @Test
    void testHashCodeDistintoParaDistintoId() {

        Notification n1 = createNotification();

        Notification n2 = createNotification()
                .setId(2);

        assertNotEquals(
                n1.hashCode(),
                n2.hashCode()
        );
    }
}
