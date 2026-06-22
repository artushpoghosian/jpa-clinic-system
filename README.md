# JPA Clinic System

A console-based clinic management system built to practice Jakarta Persistence (JPA) with Hibernate.

## Tech Stack

- Java 21
- Hibernate 6.6 (JPA provider)
- H2 in-memory database
- Maven
- Lombok

## What it covers

- **Inheritance mapping** — `Staff` as abstract base, `Doctor`, `Nurse`, `Receptionist` as subclasses using the JOINED strategy
- **All four relationship types** — `@OneToOne`, `@OneToMany`, `@ManyToOne`, `@ManyToMany`
- **JPQL** — typed queries with parameters, JOIN FETCH, subqueries
- **Criteria API** — same queries rebuilt programmatically for comparison
- **Native SQL** — department report using H2-specific functions
- **Transaction management** — explicit `EntityTransaction` begin/commit/rollback in each service

## Running

```bash
mvn exec:java
```

Make sure `JAVA_HOME` points to Java 21.

## Structure

```
entity/       — JPA entities
service/      — interfaces
service/impl/ — implementations
repository/   — JPQL, Criteria API, and native SQL queries
util/         — EntityManagerFactory singleton
```
