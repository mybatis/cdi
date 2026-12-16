/*
 *    Copyright 2013-2026 the original author or authors.
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *       https://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 */
package org.mybatis.cdi;

import jakarta.inject.Inject;
import jakarta.transaction.UserTransaction;

import org.jboss.weld.environment.se.Weld;
import org.jboss.weld.junit.jupiter.EnableWeld;
import org.jboss.weld.junit.jupiter.WeldInitiator;
import org.jboss.weld.junit.jupiter.WeldSetup;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

@TestInstance(Lifecycle.PER_CLASS)
@EnableWeld
class FooServiceJTATest {

  @WeldSetup
  public WeldInitiator weld = WeldInitiator.of(new Weld());

  @Inject
  private FooServiceJTA fooServiceJTA;

  @Inject
  private UserTransaction userTransaction;

  @Test
  void jtaShouldGetAUserWithNoTX() throws Exception {
    this.userTransaction.begin();
    Assertions.assertEquals("1-User1", this.fooServiceJTA.getUserWithNoTransaction(1).getName());
    this.userTransaction.commit();
  }

  @Test
  void jtaShouldInsertAUserAndCommit() {
    User user = new User();
    user.setId(20);
    user.setName("User20");
    this.fooServiceJTA.insertUserWithTransactional(user);
    Assertions.assertEquals(user.getName(), this.fooServiceJTA.getUserWithNoTransaction(user.getId()).getName());
  }

  @Test
  void jtaShouldInsertAUserAndRollItBack() {
    User user = new User();
    user.setId(30);
    user.setName("User30");
    try {
      this.fooServiceJTA.insertUserWithTransactionalAndFail(user);
    } catch (Exception ignore) {
      // ignored
    }
    Assertions.assertNull(this.fooServiceJTA.getUserWithNoTransaction(user.getId()));
  }

  @Test
  void jtaShouldInsertAUserAndRollBackInvocationError() throws Exception {
    User user = new User();
    user.setId(30);
    user.setName("User31");
    try {
      this.userTransaction.begin();
      this.fooServiceJTA.insertUserWithTransactionalAndRollbackInvocationError(user);
    } catch (RuntimeException ignore) {
      this.userTransaction.rollback();
    }
  }

  @Test
  void jtaShouldInsertAUserAndRollBackUndeclaredError() throws Exception {
    User user = new User();
    user.setId(30);
    user.setName("User32");
    try {
      this.userTransaction.begin();
      this.fooServiceJTA.insertUserWithTransactionalAndRollbackUndeclaredError(user);
    } catch (RuntimeException ignore) {
      this.userTransaction.rollback();
    }
  }

  @Test
  void jtaShouldInsertAUserAndRollBackWrappedException() throws Exception {
    User user = new User();
    user.setId(30);
    user.setName("User33");
    try {
      this.userTransaction.begin();
      this.fooServiceJTA.insertUserWithTransactionalAndRollbackWrappedException(user);
    } catch (RuntimeException ignore) {
      this.userTransaction.rollback();
    }
  }

  @Test
  void jtaShouldInsertAUserWithExistingJtaTxAndCommit() throws Exception {
    User user = new User();
    user.setId(40);
    user.setName("User40");
    this.userTransaction.begin();
    this.fooServiceJTA.insertUserWithTransactional(user);
    this.userTransaction.commit();
    Assertions.assertEquals(user.getName(), this.fooServiceJTA.getUserWithNoTransaction(user.getId()).getName());
  }

  @Test
  void jtaShouldInsertAUserWithExistingJtaTxAndRollItBack() throws Exception {
    User user = new User();
    user.setId(50);
    user.setName("User50");
    this.userTransaction.begin();
    this.fooServiceJTA.insertUserWithTransactional(user);
    this.userTransaction.rollback();
    Assertions.assertNull(this.fooServiceJTA.getUserWithNoTransaction(user.getId()));
  }

}
