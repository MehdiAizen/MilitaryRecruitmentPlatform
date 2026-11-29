
package com.example.militaryrecruitmentplatform.testsupport;

import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;

public class VerboseTestReporter implements TestWatcher {

    @Override
    public void testSuccessful(
            ExtensionContext context) {

        System.out.println();
        System.out.println("==============================================");
        System.out.println("TEST : " + context.getDisplayName());
        System.out.println("RESULTAT : SUCCES");
        System.out.println("==============================================");
    }

    @Override
    public void testFailed(
            ExtensionContext context,
            Throwable cause) {

        System.out.println();
        System.out.println("==============================================");
        System.out.println("TEST : " + context.getDisplayName());
        System.out.println("RESULTAT : ECHEC");
        System.out.println("ERREUR : " + cause.getMessage());
        System.out.println("==============================================");
    }

    @Override
    public void testAborted(
            ExtensionContext context,
            Throwable cause) {

        System.out.println();
        System.out.println("TEST : " + context.getDisplayName());
        System.out.println("RESULTAT : INTERROMPU");
    }
}
