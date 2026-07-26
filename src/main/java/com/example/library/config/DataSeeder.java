package com.example.library.config;

import com.example.library.entity.Author;
import com.example.library.entity.Book;
import com.example.library.entity.Loan;
import com.example.library.entity.Member;
import com.example.library.repository.AuthorRepository;
import com.example.library.repository.BookRepository;
import com.example.library.repository.LoanRepository;
import com.example.library.repository.MemberRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Inserts a small demo dataset the first time the application starts against an
 * empty database, so the API can be tried out immediately. Disable it with
 * {@code app.seed-demo-data=false} (already disabled in the test profile).
 */
@Component
@ConditionalOnProperty(name = "app.seed-demo-data", havingValue = "true")
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final AuthorRepository authorRepository;
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final LoanRepository loanRepository;

    public DataSeeder(AuthorRepository authorRepository,
                      BookRepository bookRepository,
                      MemberRepository memberRepository,
                      LoanRepository loanRepository) {
        this.authorRepository = authorRepository;
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
        this.loanRepository = loanRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (authorRepository.count() > 0) {
            log.info("Demo data skipped: the database already contains authors");
            return;
        }

        Author orwell = new Author("George", "Orwell", LocalDate.of(1903, 6, 25), "British");
        Author austen = new Author("Jane", "Austen", LocalDate.of(1775, 12, 16), "British");
        Author marquez = new Author("Gabriel", "Garcia Marquez", LocalDate.of(1927, 3, 6), "Colombian");
        authorRepository.saveAll(List.of(orwell, austen, marquez));

        Book nineteenEightyFour = new Book("Nineteen Eighty-Four", "9780451524935", 1949, "Dystopian fiction", 4, orwell);
        Book animalFarm = new Book("Animal Farm", "9780452284241", 1945, "Political satire", 3, orwell);
        Book prideAndPrejudice = new Book("Pride and Prejudice", "9780141439518", 1813, "Romance", 2, austen);
        Book emma = new Book("Emma", "9780141439587", 1815, "Romance", 2, austen);
        Book hundredYears = new Book("One Hundred Years of Solitude", "9780060883287", 1967, "Magical realism", 5, marquez);
        bookRepository.saveAll(List.of(nineteenEightyFour, animalFarm, prideAndPrejudice, emma, hundredYears));

        Member ada = new Member("Ada", "Lovelace", "ada.lovelace@example.com",
                "+994 50 111 22 33", LocalDate.now().minusMonths(8));
        Member alan = new Member("Alan", "Turing", "alan.turing@example.com",
                "+994 50 444 55 66", LocalDate.now().minusMonths(3));
        memberRepository.saveAll(List.of(ada, alan));

        LocalDate today = LocalDate.now();

        Loan adaLoan = new Loan(nineteenEightyFour, ada, today.minusDays(3), today.plusDays(11));
        nineteenEightyFour.decreaseAvailableCopies();

        // Deliberately overdue, so the "overdue" flag can be seen in the responses.
        Loan alanLoan = new Loan(hundredYears, alan, today.minusDays(30), today.minusDays(16));
        hundredYears.decreaseAvailableCopies();

        loanRepository.saveAll(List.of(adaLoan, alanLoan));
        bookRepository.saveAll(List.of(nineteenEightyFour, hundredYears));

        log.info("Demo data inserted: {} authors, {} books, {} members, {} loans",
                authorRepository.count(), bookRepository.count(), memberRepository.count(), loanRepository.count());
    }
}
