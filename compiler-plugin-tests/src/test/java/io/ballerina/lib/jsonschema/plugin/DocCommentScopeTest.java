/*
 * Copyright (c) 2026, WSO2 LLC. (http://www.wso2.com).
 *
 * WSO2 LLC. licenses this file to you under the Apache License,
 * Version 2.0 (the "License"); you may not use this file except
 * in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied. See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */

package io.ballerina.lib.jsonschema.plugin;

import io.ballerina.compiler.syntax.tree.FunctionDefinitionNode;
import io.ballerina.compiler.syntax.tree.ModulePartNode;
import io.ballerina.projects.Document;
import io.ballerina.projects.DocumentId;
import io.ballerina.projects.Module;
import io.ballerina.projects.ProjectEnvironmentBuilder;
import io.ballerina.projects.directory.BuildProject;
import io.ballerina.projects.environment.Environment;
import io.ballerina.projects.environment.EnvironmentBuilder;
import io.ballerina.tools.text.TextDocument;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;

/**
 * Tests {@link DocCommentModificationTask} with a {@link DocCommentScope}, as another compiler plugin runs it.
 */
public class DocCommentScopeTest {

    private static final Path PROJECT = Paths.get("src", "test", "resources", "ballerina_sources",
            "doc_comment_tests", "04_scoped").toAbsolutePath();
    private static final Path DISTRIBUTION_PATH = Paths.get(System.getProperty("ballerina.home",
            Paths.get("../", "target", "ballerina-runtime").toString())).toAbsolutePath();

    private static final DocCommentScope SCOPE = scope(
            Set.of("Included", "Taken", "Imported", "Unnamed", "Quoted"), Set.of("inScope"));

    @Test
    public void testOnlyScopedTypesAreAnnotated() {
        String source = modified("main.bal", SCOPE);
        Assert.assertTrue(source.contains("@__jsonschema2:Description {value: \"A type in scope.\"}"), source);
        Assert.assertTrue(source.contains("@__jsonschema2:Description {value: \"A field in scope\"}"), source);
        Assert.assertFalse(source.contains("out of scope\"}"), source);
    }

    @Test
    public void testOnlyScopedFunctionsAreAnnotated() {
        String source = modified("main.bal", SCOPE);
        Assert.assertTrue(source.contains("@__jsonschema2:Description {value: \"An inline field in scope\"}"), source);
        Assert.assertFalse(source.contains("An inline field out of scope\"}"), source);
        Assert.assertFalse(source.contains("Same name in a class\"}"), source);
        Assert.assertFalse(source.contains("Local detail\"}"), source);
        Assert.assertFalse(source.contains("@__jsonschema2:Default"), source);
    }

    @Test
    public void testMissingImportIsAdded() {
        // `namespaces.bal` binds `__jsonschema` and `__jsonschema1`, which no other file of the module can reuse.
        String source = modified("main.bal", SCOPE);
        Assert.assertTrue(source.contains("import ballerina/jsonschema as __jsonschema2;"), source);
        String taken = modified("prefix_taken.bal", SCOPE);
        Assert.assertTrue(taken.contains("import ballerina/jsonschema as __jsonschema3;"), taken);
        Assert.assertTrue(taken.contains(
                "@__jsonschema3:Description {value: \"A type in a file where the default prefix is taken.\"}"), taken);
    }

    @Test
    public void testAddedImportDoesNotOptIntoTheUnscopedTask() {
        Document document = load("main.bal");
        Document annotated = document.modify().withContent(modified("main.bal", SCOPE)).apply();
        Assert.assertNull(DocCommentModificationTask.modifyDocument(annotated, null));
        Assert.assertNull(DocCommentModificationTask.modifyDocument(annotated, SCOPE));
    }

    @Test
    public void testUnderscoreImportGetsAPrefix() {
        String source = modified("underscore.bal", SCOPE);
        Assert.assertTrue(source.contains("import ballerina/jsonschema as jsonschema;"), source);
        Assert.assertTrue(source.contains("@jsonschema:Description {value: \"A type in a file with an `_` import.\"}"),
                source);
    }

    @Test
    public void testExistingDescriptionsWin() {
        String source = modified("quoted_prefix.bal", SCOPE);
        Assert.assertTrue(source.contains("@'js:Description {value: \"Mine\"}"), source);
        Assert.assertFalse(source.contains("Not used\"}"), source);
        Assert.assertTrue(source.contains("@js:Description {value: \"A documented field\"}"), source);
    }

    @Test
    public void testExistingImportIsUsed() {
        String source = modified("imported.bal", SCOPE);
        Assert.assertTrue(source.contains("@js:Description {value: \"A type in a file that already imports the "
                + "library.\"}"), source);
        Assert.assertEquals(source.indexOf("import ballerina/jsonschema"),
                source.lastIndexOf("import ballerina/jsonschema"), source);
    }

    @Test
    public void testNothingInScopeLeavesTheDocumentAlone() {
        Assert.assertNull(modify("main.bal", scope(Set.of(), Set.of())));
    }

    @Test
    public void testNoScopeNeedsTheImport() {
        Assert.assertNull(modify("main.bal", null));
    }

    private static DocCommentScope scope(Set<String> types, Set<String> functions) {
        return new DocCommentScope() {
            @Override
            public boolean includesType(Document document, String typeName) {
                return types.contains(typeName);
            }

            @Override
            public boolean includesFunction(Document document, FunctionDefinitionNode function) {
                return function.parent() instanceof ModulePartNode
                        && functions.contains(function.functionName().text());
            }
        };
    }

    private static String modified(String fileName, DocCommentScope scope) {
        TextDocument modified = modify(fileName, scope);
        Assert.assertNotNull(modified, fileName);
        return modified.toString();
    }

    private static TextDocument modify(String fileName, DocCommentScope scope) {
        return DocCommentModificationTask.modifyDocument(load(fileName), scope);
    }

    private static Document load(String fileName) {
        Environment environment = EnvironmentBuilder.getBuilder().setBallerinaHome(DISTRIBUTION_PATH).build();
        BuildProject project = BuildProject.load(ProjectEnvironmentBuilder.getBuilder(environment), PROJECT);
        Module module = project.currentPackage().getDefaultModule();
        for (DocumentId documentId : module.documentIds()) {
            Document document = module.document(documentId);
            if (document.name().equals(fileName)) {
                return document;
            }
        }
        throw new AssertionError("document not found: " + fileName);
    }
}
