package org.ryu.todo.todojava;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
@Import(TestcontainesConfiguration.class)
public abstract class AbstractIntegrationTest {
}
