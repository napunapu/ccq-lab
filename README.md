# ccq-lab

The lab repository of KnowledgeStep's Claude Code quick start, for SAP
integration consultants. Everything in it belongs to Kestrel Wholesale,
a fictional wholesaler, and every value is made up. The labs themselves
are in the course; set it up as the course's lab set-up guide shows.

## What is here

- `src/main/groovy/`: Groovy scripts of the kind SAP Cloud Integration
  runs, with their unit tests in `src/test/groovy/`
- `src/main/xslt/`: an XSLT mapping of the kind SAP Cloud Integration
  runs, with its unit test in `src/test/groovy/`
- `messages/`: prepared messages for each script and mapping, and the
  outputs a person expects (`*.expected`)
- `schemas/order.xsd`: the order export's schema
- `client-folder/`: stands for a client's real material; Claude Code's
  settings in `.claude/settings.json` deny reading it
- `iflows/order-replication/`: an exported integration flow, synthetic
  and simplified
- `docs/`: the order service's error handling, the sales order import
  that the mapping implements and a specification of an invoice
  interface

## Commands

- `./setup-toolchain`: points Maven at SapMachine 21 in
  `~/.m2/toolchains.xml` and, where Maven runs on Java 24 or later,
  writes `.mvn/jvm.config`, which Git ignores, so that Maven does not
  warn about `sun.misc.Unsafe` on every run
- `./check-setup`: checks the set-up and runs the tests
- `./check-messages <script or mapping> [branch]`: runs a script or a
  mapping on its prepared messages, such as `./check-messages
  set-order-priority` or `./check-messages order-to-sales-order`, and
  compares the output with the expected outputs. With a branch, such as
  `./check-messages set-order-priority lab/first-colleagues-change`, it
  checks that branch's version against this folder's expected outputs
  without switching to it
- `./lab-reset <lab> [part]`: puts a lab back to where it, or one of
  its parts, starts, such as `./lab-reset first-task 2`; run it without
  arguments to see the labs. It changes only the lab's own files and
  branches: it throws away their uncommitted changes and switches to
  the branch the part starts on. For the whole lab or its first part it
  also deletes the lab's new files and takes your commits for the lab
  off the top of `main`; a later part keeps the expected outputs you
  wrote in the earlier ones
- `./check-synthetic <file>`: checks that a synthetic order sample is
  valid against the schema and holds no value from `client-folder/`
- `mvn test`: the unit tests

## Branches

- `main`: where the labs start
- `lab/first-colleagues-change` and `lab/colleague-error-response`:
  changes prepared for two labs, made as if by an earlier Claude Code
  session

## Requirements

WSL2 on Windows 11 (or Linux), Git, Maven, SapMachine 21 and Claude
Code. The tests run on SAP Cloud Integration's runtime versions: Java 21
and Groovy 2.4.21. The mapping runs in XSLT 3.0, as the XSLT Mapping
step does from its version 1.2, on Saxon-HE 9.9.1, the open-source
edition of the Saxon-EE 9.9.1 that the runtime reports. SAP's
`script.api` and `generic.api` come from Maven Central under the SAP
Developer License Agreement 3.0, which you accept by downloading them;
this repository never contains them. The test sources include minimal
stand-ins for two Camel 2 classes and use the JavaBeans Activation
Framework, as SAP's `Message` interface refers to them.

## Licence

MIT, see `LICENSE`.
