# Contributing to Cherry Picker

**Repository**: [https://github.com/kbadinger/cherry-picker](https://github.com/kbadinger/cherry-picker)

## ⚠️ Important Notice

**This is a historical archive from 2006-2007 that is NOT actively maintained.**

This repository exists for **educational and historical documentation purposes only**. As such, contribution guidelines differ from typical active projects.

---

## 📝 Contribution Policy

### What We Accept ✅

We welcome contributions in the following areas:

#### 1. Documentation Improvements
- Corrections to technical inaccuracies
- Additional historical context or information
- Clarifications of how the system works
- Better explanations of algorithms or approaches
- Links to related resources or papers

**Example**: "Added context about Microsoft JDBC driver versions used in 2006"

#### 2. Historical Context
- Information about the market environment of 2006-2007
- Context about technology landscape of the era
- Comparisons to modern approaches
- Academic research relevant to the techniques used

**Example**: "Added note about transaction costs in 2006 vs today"

#### 3. Educational Resources
- Tutorials on classical time-series forecasting
- Explanations of statistical models used
- Comparisons with modern ML approaches
- Case studies using this codebase

**Example**: "Created tutorial comparing exponential smoothing to LSTM"

---

### What We Do NOT Accept ❌

The following contributions will **not** be accepted:

#### ❌ Code Changes
- Bug fixes to historical code
- Feature additions
- Performance optimizations
- Security patches
- Dependency updates

**Why**: The code is preserved as-is for historical accuracy. Fixing it would alter the historical record.

#### ❌ Modernization Attempts
- Pull requests updating Java version
- Library upgrades
- Refactoring for modern best practices
- Adding tests or CI/CD

**Why**: This defeats the purpose of preserving historical code. If you want to modernize it, fork the repository.

#### ❌ Production-Ready Changes
- Making it secure for real use
- Adding authentication
- Fixing SQL injection vulnerabilities
- Production deployment configurations

**Why**: This system should NOT be used in production. We don't want to create the impression that it's safe to use.

---

## 🤝 How to Contribute

### Documentation Contributions

1. **Fork the repository**
   ```bash
   git clone https://github.com/yourusername/cherry-picker.git
   cd cherry-picker
   git checkout -b improve-docs
   ```

2. **Make your changes**
   - Edit the relevant Markdown files
   - Add new documentation if needed
   - Ensure accuracy and clarity

3. **Submit a pull request**
   - Clearly explain what you're adding/changing
   - Reference any sources for historical information
   - Keep changes focused on documentation only

### Historical Research Contributions

If you have historical information to add:

1. **Open an issue first** to discuss the addition
2. **Provide sources** where possible
3. **Context matters** - explain why this information is relevant
4. **Be respectful** of the historical nature of the project

### Educational Resource Contributions

If you've created educational content based on this codebase:

1. **Open an issue** with a link to your resource
2. **Describe the content** (tutorial, blog post, video, etc.)
3. **We may add a link** to a "Community Resources" section

---

## 📋 Guidelines

### Writing Style

When contributing documentation:

- ✅ **Be clear and concise**
- ✅ **Use proper grammar and spelling**
- ✅ **Maintain consistent formatting** with existing docs
- ✅ **Be respectful** of the original work
- ✅ **Provide context** for historical claims
- ❌ **Don't be condescending** about "old" approaches
- ❌ **Don't claim superiority** of modern methods without context
- ❌ **Don't make unsourced historical claims**

### Historical Accuracy

When adding historical context:

- ✅ **Cite sources** when possible (articles, papers, documentation)
- ✅ **Distinguish facts from interpretation**
- ✅ **Acknowledge uncertainty** if you're not sure
- ✅ **Respect the technology of its era**
- ❌ **Don't present opinion as fact**
- ❌ **Don't judge 2006 code by 2025 standards unfairly**

### Technical Accuracy

When discussing technical details:

- ✅ **Test your claims** if possible
- ✅ **Link to documentation** of libraries/technologies
- ✅ **Explain complex concepts clearly**
- ✅ **Provide code examples** where helpful
- ❌ **Don't make claims about code you haven't read**
- ❌ **Don't assume behavior without verification**

---

## 🔍 Code of Conduct

### Be Respectful

This code was written by a solo developer in 2006-2007 as a personal project. When discussing it:

- ✅ Critique the code professionally
- ✅ Focus on learning and education
- ✅ Acknowledge the achievement for its era
- ✅ Be constructive in observations
- ❌ Don't mock or ridicule the code
- ❌ Don't be dismissive of "old" approaches
- ❌ Don't make personal attacks

### Be Educational

The purpose of this archive is education:

- ✅ Help others learn from historical code
- ✅ Explain why certain approaches were used
- ✅ Show how the field has evolved
- ✅ Make complex concepts accessible
- ❌ Don't gatekeep knowledge
- ❌ Don't assume everyone knows context
- ❌ Don't use unnecessarily complex jargon

### Be Honest

When discussing limitations:

- ✅ Point out security issues clearly
- ✅ Explain why certain patterns are problematic
- ✅ Provide modern alternatives for comparison
- ✅ Be transparent about risks
- ❌ Don't hide or downplay security issues
- ❌ Don't encourage unsafe usage
- ❌ Don't mislead about capabilities

---

## 📖 Documentation Structure

### Current Documentation Files

```
/
├── README.md                   # Main overview and getting started
├── PROJECT_OVERVIEW.md         # Detailed technical analysis
├── LICENSE                    # MIT License with disclaimers
├── SECURITY.md               # Security considerations and warnings
├── CONTRIBUTING.md           # This file
├── docs/
│   ├── DATABASE_SCHEMA.md   # Complete database documentation
│   └── CONFIGURATION.md     # XML configuration guide
└── .github/
    └── ISSUE_TEMPLATE/      # Issue templates
```

### Adding New Documentation

If you want to add new documentation files:

1. **Propose the addition** via an issue first
2. **Follow the existing structure** and formatting
3. **Place files logically** (docs/ for technical, root for general)
4. **Update README.md** to link to new docs
5. **Maintain consistent tone** with existing documentation

---

## 🐛 Reporting Issues

### Valid Issues ✅

You can open issues for:

- **Documentation errors**: Typos, inaccuracies, broken links
- **Clarification requests**: "Can you explain how X works?"
- **Historical questions**: "What was the market like in 2006?"
- **Educational questions**: "How does exponential smoothing work?"
- **Request for discussion**: Topics related to the project

### Invalid Issues ❌

Do NOT open issues for:

- **Bugs in the code**: We know it has bugs, it's historical
- **Security vulnerabilities**: We know it's insecure, see SECURITY.md
- **Feature requests**: This is not actively developed
- **"Help me run this"**: Not supported, documentation only
- **"Fix this for production"**: Absolutely not

### Issue Template

When opening an issue, please use one of the templates in `.github/ISSUE_TEMPLATE/`:

- `documentation.md` - For documentation improvements
- `question.md` - For questions about the system
- `historical-context.md` - For adding historical information

---

## 🎓 Educational Use

### Using in Academic Context

If you're using this codebase for academic purposes:

**You may**:
- Analyze the code in papers or presentations
- Use it as an example of historical systems
- Compare it to modern approaches
- Cite it in academic work

**Please**:
- Attribute properly (see CITATION.cff if we add one)
- Provide context about its era (2006-2007)
- Don't present it as modern best practices
- Link to the GitHub repository

**Citation Format**:
```
Badinger, K. (2006-2007). Cherry Picker: Quantitative Trading System
[Computer software]. Archived 2025. https://github.com/yourusername/cherry-picker
```

### Using in Teaching

If you're an educator:

**Appropriate Uses**:
- Example of legacy code for refactoring exercises
- Case study in software evolution
- Historical comparison in finance courses
- Security anti-patterns demonstration
- Time-series analysis examples

**Inappropriate Uses**:
- As a template for production systems
- As example of best practices (without caveats)
- For actual trading in student projects

**We'd love to hear** if you're using this in a course! Open an issue to let us know.

---

## 🔧 Forking for Modernization

Want to modernize this system? Great! Here's how:

### Fork It
```bash
git clone https://github.com/yourusername/cherry-picker.git
cd cherry-picker
git checkout -b modernize
```

### Make It Yours
- Rename the project (to avoid confusion)
- Update all dependencies
- Fix security issues
- Add tests and CI/CD
- Document your changes

### Credit the Original
```markdown
# Modern Cherry Picker

A modernized version of the [Cherry Picker (2006-2007)](https://github.com/original/cherry-picker)
historical trading system, updated with current best practices and technologies.

Original concept by Kevin Badinger (2006-2007). This fork is independently maintained.
```

### Don't Submit Back
- Your modern version should be a separate project
- Don't create pull requests to merge modernization back
- This keeps the historical archive intact
- You're free to build on the concepts independently

---

## 📧 Contact

### For General Questions
- Open a GitHub issue (preferred)
- Use the appropriate issue template
- Be clear and specific

### For Documentation Contributions
- Submit a pull request
- Follow the guidelines above
- Be patient - this is not actively maintained

### For Academic/Research Inquiries
- Open an issue to start a discussion
- Provide context about your use case
- We're happy to help with educational efforts

### For Media/Press
- Open an issue for discussion
- Clearly state your affiliation and purpose
- Respect the historical and educational nature of the project

---

## 🙏 Acknowledgments

Thank you for your interest in this historical archive!

Contributions that improve documentation, add historical context, or enhance educational value are genuinely appreciated.

Remember: The goal is to preserve and learn from history, not to fix or modernize it.

---

## 📋 Quick Reference

### ✅ DO
- Improve documentation
- Add historical context
- Ask educational questions
- Share resources you've created
- Be respectful and constructive

### ❌ DON'T
- Submit code fixes
- Request feature additions
- Try to make it production-ready
- Open bug reports
- Demand support or maintenance

---

**Thank you for contributing to the preservation of trading technology history!**

---

Last Updated: 2025
Status: Historical Archive - Limited contributions accepted
Focus: Documentation, historical context, educational resources only
