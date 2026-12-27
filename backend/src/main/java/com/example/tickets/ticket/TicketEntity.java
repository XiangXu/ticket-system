package com.example.tickets.ticket;

import java.time.OffsetDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.ReadOnlyProperty;
import org.springframework.data.relational.core.mapping.Table;

/**
 * tickets 表的一行。id 和 createdAt 由数据库生成，新建时为 null。
 * 框架会给显式指定的表名加引号并保留大小写，所以必须写成 Oracle 中实际的大写。
 */
@Table("TICKETS")
record TicketEntity(
        @Id Long id,
        String title,
        String description,
        Priority priority,
        TicketStatus status,
        @ReadOnlyProperty OffsetDateTime createdAt) {

    static TicketEntity open(String title, String description, Priority priority) {
        return new TicketEntity(null, title, description, priority, TicketStatus.OPEN, null);
    }
}
